Feature: CU-11 — Mantener categorías de servicio

  Background:
    Given Laura Castro Mora es Administradora de la Plataforma con una sesión iniciada
    And existen las categorías activas:
      | Categoría                  | Tarifa mínima | Tarifa máxima | Comisión |
      | Limpieza de tanque séptico | ₡60 000       | ₡120 000      | 10 %     |
      | Flete                      | ₡25 000       | ₡50 000       | 12 %     |
      | Reparación de urgencia     | ₡20 000       | ₡45 000       | 15 %     |

  Scenario: Flujo Principal — Administradora crea una categoría
    When Laura selecciona la opción de crear una categoría
    And indica el nombre "Desatoro de cañerías", la tarifa mínima ₡15 000, la tarifa máxima ₡35 000 y la comisión 12 %
    And confirma la creación
    Then la categoría "Desatoro de cañerías" queda registrada en estado activo con esos valores
    And la lista de categorías muestra 4 categorías activas
    And "Desatoro de cañerías" aparece entre las categorías que un Cliente puede elegir al publicar una solicitud
    And "Desatoro de cañerías" aparece entre las categorías que un Prestador de Servicio puede elegir al registrar su perfil

  Scenario: FA-01 — Administradora modifica la tarifa máxima de una categoría
    Given la solicitud SOL-0230 de la categoría "Flete" se publicó con la tarifa máxima ₡50 000
    When Laura modifica la tarifa máxima de "Flete" a ₡55 000
    And confirma la modificación
    Then la categoría "Flete" queda con la tarifa máxima ₡55 000
    And la solicitud SOL-0230 conserva la tarifa máxima ₡50 000
    And una solicitud de "Flete" publicada después del cambio usa la tarifa máxima ₡55 000

  Scenario: FA-02 — Administradora desactiva una categoría con solicitudes publicadas
    Given existe la categoría activa "Desatoro de cañerías"
    And la solicitud SOL-0233 se publicó en la categoría "Desatoro de cañerías"
    When Laura desactiva la categoría "Desatoro de cañerías"
    And confirma la desactivación
    Then la categoría "Desatoro de cañerías" queda en estado inactivo
    And "Desatoro de cañerías" no aparece entre las categorías que un Cliente puede elegir al publicar una solicitud
    And "Desatoro de cañerías" no aparece entre las categorías que un Prestador de Servicio puede elegir al registrar su perfil
    And la solicitud SOL-0233 conserva la categoría "Desatoro de cañerías"

  Scenario: FA-03a — La tarifa máxima es menor que la tarifa mínima
    When Laura intenta crear la categoría "Mudanza local" con la tarifa mínima ₡40 000, la tarifa máxima ₡30 000 y la comisión 12 %
    Then el sistema no guarda la categoría
    And el sistema informa que la tarifa máxima no puede ser menor que la tarifa mínima

  Scenario: FA-03b — La tarifa mínima es ₡0
    When Laura intenta crear la categoría "Mudanza local" con la tarifa mínima ₡0, la tarifa máxima ₡30 000 y la comisión 12 %
    Then el sistema no guarda la categoría
    And el sistema informa que la tarifa mínima debe ser mayor que ₡0

  Scenario: FA-03c — El porcentaje de comisión es mayor que 100 %
    When Laura intenta crear la categoría "Mudanza local" con la tarifa mínima ₡30 000, la tarifa máxima ₡60 000 y la comisión 120 %
    Then el sistema no guarda la categoría
    And el sistema informa que el porcentaje de comisión debe estar entre 0 % y 100 %

  Scenario: FA-03d — Falta la tarifa máxima
    When Laura intenta crear la categoría "Mudanza local" con la tarifa mínima ₡30 000, sin tarifa máxima y con la comisión 12 %
    Then el sistema no guarda la categoría
    And el sistema informa que falta la tarifa máxima

  Scenario: FA-03e — El nombre tiene más de 80 caracteres
    When Laura intenta crear una categoría con un nombre de 81 caracteres, la tarifa mínima ₡30 000, la tarifa máxima ₡60 000 y la comisión 12 %
    Then el sistema no guarda la categoría
    And el sistema informa que el nombre no puede tener más de 80 caracteres

  Scenario: FA-03f — Una tarifa tiene más de 2 decimales
    When Laura intenta crear la categoría "Mudanza local" con la tarifa mínima ₡30 000, la tarifa máxima ₡60 000,555 y la comisión 12 %
    Then el sistema no guarda la categoría
    And el sistema informa que las tarifas y el porcentaje de comisión admiten como máximo 2 decimales

  Scenario: FA-04— El nombre ya pertenece a otra categoría
    When Laura intenta crear la categoría "Flete" con la tarifa mínima ₡30 000, la tarifa máxima ₡60 000 y la comisión 10 %
    Then el sistema no guarda la categoría
    And el sistema informa que el nombre "Flete" ya está en uso
    And la categoría "Flete" conserva la tarifa mínima ₡25 000, la tarifa máxima ₡50 000 y la comisión 12 %

  Scenario: FA-05 — Administradora cancela una modificación
    When Laura modifica la comisión de "Reparación de urgencia" a 20 %
    And cancela la modificación antes de confirmarla
    Then la categoría "Reparación de urgencia" conserva la comisión 15 %
