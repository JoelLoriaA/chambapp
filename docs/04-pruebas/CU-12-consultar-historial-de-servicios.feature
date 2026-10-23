Feature: CU-12 — Consultar historial de servicios

  Background:
    Given existen los servicios:
      | Solicitud | Categoría                  | Cliente             | Prestador            | Estado     | Fecha      | Tarifa final |
      | SOL-0217  | Reparación de urgencia     | Andrea Chaves Rojas | Jorge Brenes Campos  | Completado | 2026-10-14 | ₡30 000      |
      | SOL-0198  | Flete                      | Andrea Chaves Rojas | Carlos Méndez Solano | Cancelado  | 2026-10-02 |              |
      | SOL-0150  | Limpieza de tanque séptico | Andrea Chaves Rojas | Luis Quirós Arce     | Completado | 2026-09-20 | ₡85 000      |
      | SOL-0222  | Reparación de urgencia     | Sofía Mata Fallas   | Jorge Brenes Campos  | Completado | 2026-10-16 | ₡25 000      |
      | SOL-0240  | Flete                      | Andrea Chaves Rojas | Carlos Méndez Solano | Confirmado | 2026-10-18 |              |

  Scenario: Flujo Principal — Cliente consulta su historial y abre un comprobante
    Given Andrea Chaves Rojas es una Cliente con una sesión iniciada
    When selecciona la opción de consultar su historial de servicios
    Then el sistema muestra, en este orden, SOL-0217, SOL-0198 y SOL-0150
    And SOL-0217 se muestra con la categoría "Reparación de urgencia", la fecha 2026-10-14, el estado "Completado", la tarifa final ₡30 000 y el prestador "Jorge Brenes Campos"
    And el historial no muestra SOL-0222, que pertenece a otra cliente
    And el historial no muestra SOL-0240, que todavía está en curso
    When selecciona SOL-0217
    Then el sistema muestra el comprobante de SOL-0217

  Scenario: Flujo Principal — Prestador consulta su historial
    Given Jorge Brenes Campos es un Prestador de Servicio con una sesión iniciada
    When selecciona la opción de consultar su historial de servicios
    Then el sistema muestra, en este orden, SOL-0222 y SOL-0217
    And SOL-0217 se muestra con el nombre de la cliente "Andrea Chaves Rojas"
    And SOL-0222 se muestra con el nombre de la cliente "Sofía Mata Fallas"
    And el historial no muestra SOL-0198 ni SOL-0150

  Scenario: FA-01 — Cliente sin servicios terminados
    Given Pedro Vargas Ulate es un Cliente recién registrado con una sesión iniciada
    When selecciona la opción de consultar su historial de servicios
    Then el sistema informa que todavía no tiene servicios en su historial

  Scenario: FA-02 — Cliente abre un servicio cancelado
    Given Andrea Chaves Rojas es una Cliente con una sesión iniciada
    And Andrea canceló SOL-0198 el 2026-10-02, después de haber confirmado a Carlos Méndez Solano
    And Andrea consulta su historial de servicios
    When selecciona SOL-0198
    Then el sistema muestra la categoría "Flete", la fecha de cancelación 2026-10-02, que la canceló Andrea Chaves Rojas y el prestador "Carlos Méndez Solano"
    And el sistema indica que el servicio no tiene tarifa final ni comprobante
