Feature: CU-02 — Registrar perfil de prestador

  Background:
    Given existen las categorías activas "Limpieza de tanque séptico", "Flete" y "Reparación de urgencia"

  Scenario: Flujo Principal — Prestador registra su perfil con sus datos de identidad
    Given Jorge Brenes Campos no tiene una cuenta registrada
    When selecciona la opción de registrar un perfil de Prestador de Servicio
    And indica el nombre completo "Jorge Brenes Campos", la identificación "1-0000-0001", el teléfono "8000-0001", el correo "jorge.brenes@correo.cr" y la contraseña "Fuga2026x"
    And adjunta una fotografía legible de su documento de identidad y una fotografía de perfil
    And indica la cuenta bancaria terminada en 0912
    And elige la categoría "Reparación de urgencia"
    And indica la zona de cobertura "Cartago, Paraíso y Oreamuno" y la disponibilidad "lunes a sábado, de 7:00 a. m. a 6:00 p. m."
    And confirma el registro
    Then el perfil de Jorge Brenes Campos queda registrado en estado "Pendiente de verificación"
    And el sistema informa a Jorge que recibirá solicitudes cuando el Administrador de la Plataforma apruebe su perfil
    And el perfil de Jorge aparece entre los pendientes de verificación del Administrador de la Plataforma
    And Jorge no recibe notificaciones de solicitudes de "Reparación de urgencia" en Cartago

  Scenario: FA-01 — Falta un dato obligatorio
    Given Jorge Brenes Campos no tiene una cuenta registrada
    And completó todos los datos del registro excepto la cuenta bancaria
    When confirma el registro
    Then el sistema no registra el perfil
    And el sistema informa que falta la cuenta bancaria

  Scenario: FA-02 — La identificación ya está registrada
    Given Jorge Brenes Campos tiene un perfil registrado con la identificación "1-0000-0001"
    And Pablo Jiménez Arce no tiene una cuenta registrada
    When Pablo completa el registro con la identificación "1-0000-0001" y el correo "pablo.jimenez@correo.cr"
    And confirma el registro
    Then el sistema no registra el perfil de Pablo
    And el sistema informa que el número de identificación ya está registrado

  Scenario: FA-03 — Falta la fotografía de perfil
    Given Jorge Brenes Campos no tiene una cuenta registrada
    And completó todos los datos del registro y adjuntó la fotografía de su documento de identidad
    And no adjuntó la fotografía de perfil
    When confirma el registro
    Then el sistema no registra el perfil
    And el sistema informa que debe adjuntar la fotografía de perfil

  Scenario: FA-04 — Prestador abandona el registro antes de confirmarlo
    Given Jorge Brenes Campos no tiene una cuenta registrada
    And indicó su nombre completo, su identificación y la categoría "Reparación de urgencia"
    When cancela el registro sin confirmarlo
    Then el sistema no registra ningún perfil para Jorge Brenes Campos
    And no aparece ningún perfil de Jorge entre los pendientes de verificación
