Feature: CU-07 — Consultar comisiones

  Background:
    Given Laura Castro Mora es Administradora de la Plataforma con una sesión iniciada
    And las categorías tienen las comisiones "Limpieza de tanque séptico" 10 %, "Flete" 12 % y "Reparación de urgencia" 15 %
    And existen los servicios en estado "Completado":
      | Solicitud | Categoría                  | Fecha      | Tarifa final | Método de pago |
      | SOL-0103  | Flete                      | 2026-09-03 | ₡35 000      | Efectivo       |
      | SOL-0110  | Limpieza de tanque séptico | 2026-09-08 | ₡60 000      | Tarjeta        |
      | SOL-0121  | Reparación de urgencia     | 2026-09-12 | ₡25 000      | Tarjeta        |

  Scenario: Flujo Principal — Administradora consulta las comisiones de un rango de fechas
    When Laura selecciona la opción de consultar comisiones
    And indica el rango del 2026-09-01 al 2026-09-15
    Then el sistema muestra SOL-0103 con la comisión ₡4 200 registrada como saldo pendiente
    And muestra SOL-0110 con la comisión ₡6 000 registrada como retenida
    And muestra SOL-0121 con la comisión ₡3 750 registrada como retenida
    And cada servicio aparece con su categoría, su fecha, su tarifa final y su método de pago
    And el total de comisiones del rango es ₡13 950, con ₡9 750 retenidas y ₡4 200 como saldo pendiente

  Scenario: FA-01 — No hay servicios completados en el rango
    Given no existe ningún servicio en estado "Completado" entre el 2026-08-01 y el 2026-08-15
    When Laura indica el rango del 2026-08-01 al 2026-08-15
    Then el sistema informa que no hay servicios completados en ese rango
    And el total de comisiones mostrado es ₡0

  Scenario: FA-02 — Rango de fechas inválido
    When Laura indica la fecha de inicio 2026-09-15 y la fecha de fin 2026-09-01
    Then el sistema no muestra resultados
    And el sistema informa que la fecha de inicio no puede ser posterior a la fecha de fin

  Scenario: FA-03 — Administradora filtra las comisiones por categoría
    Given Laura consultó el rango del 2026-09-01 al 2026-09-15
    When elige la categoría "Flete"
    Then el sistema muestra solo SOL-0103 con la comisión ₡4 200 registrada como saldo pendiente
    And el total de comisiones mostrado es ₡4 200

  Scenario: Un servicio cancelado no aparece en la consulta
    Given el servicio de SOL-0115 de la categoría "Flete" se canceló el 2026-09-10
    When Laura indica el rango del 2026-09-01 al 2026-09-15
    Then el sistema no muestra SOL-0115
    And el total de comisiones del rango sigue siendo ₡13 950
