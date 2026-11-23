Feature: CU-02 — Registrar perfil de prestador

  Background:
    Given existen las categorías activas "Limpieza de tanque séptico", "Flete" y "Reparación de urgencia"

  # Las fotografías (brecha 12), la disponibilidad horaria (CU-14, brecha 5) y el documento DIMEX (brecha 13) no se piden
  # en este registro. La cuenta de acceso se crea junto con el perfil.
  Scenario: Flujo Principal — Prestador registra su perfil con sus datos de identidad
    Given Mario Solís Vega no tiene una cuenta registrada
    When selecciona la opción de registrar un perfil de Prestador de Servicio
    And indica el nombre completo "Mario Solís Vega", la cédula "1-0000-0003", el teléfono "8000-0004", el correo "mario.solis@correo.cr" y la contraseña "Fletes2026"
    And indica la cuenta bancaria IBAN terminada en 4471
    And elige la categoría "Flete"
    And elige los cantones "Cartago" y "Paraíso" como su zona de cobertura
    And confirma el registro
    Then se crea la cuenta de Mario Solís Vega y su perfil queda registrado en estado "Pendiente de verificación"
    And el sistema informa a Mario que recibirá solicitudes cuando el Administrador de la Plataforma apruebe su perfil
    And el sistema muestra la cuenta bancaria terminada en 4471
    And Mario no recibe notificaciones de solicitudes de "Flete" en Cartago

  Scenario: FA-01 — Falta un dato obligatorio
    Given Mario Solís Vega no tiene una cuenta registrada
    And completó todos los datos del registro excepto la cuenta bancaria
    When confirma el registro
    Then el sistema no registra el perfil
    And el sistema informa que falta la cuenta bancaria

  Scenario: FA-02 — La identificación ya está registrada
    Given Jorge Brenes Campos tiene un perfil registrado con la cédula "1-0000-0001"
    And Pablo Jiménez Arce no tiene una cuenta registrada
    When Pablo completa el registro con la cédula "1-0000-0001" y el correo "pablo.jimenez@correo.cr"
    And confirma el registro
    Then el sistema no registra el perfil de Pablo
    And el sistema informa que el número de identificación ya está registrado

  # DIFERIDO (brecha 12): el registro no pide fotografías en el núcleo. El escenario se conserva como referencia
  # hasta que se agregue la carga de la fotografía del documento de identidad y la fotografía de perfil.
  Scenario: FA-03 — Falta la fotografía de perfil (diferido)
    Given Mario Solís Vega no tiene una cuenta registrada
    And completó todos los datos del registro y adjuntó la fotografía de su documento de identidad
    And no adjuntó la fotografía de perfil
    When confirma el registro
    Then el sistema no registra el perfil
    And el sistema informa que debe adjuntar la fotografía de perfil

  Scenario: FA-04 — Prestador abandona el registro antes de confirmarlo
    Given Mario Solís Vega no tiene una cuenta registrada
    And indicó su nombre completo, su cédula y la categoría "Flete"
    When cancela el registro sin confirmarlo
    Then el sistema no registra ninguna cuenta ni perfil para Mario Solís Vega
    And el formulario queda vacío al volver a abrirlo
