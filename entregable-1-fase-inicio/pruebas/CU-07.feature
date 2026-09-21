Feature: CU-07 — Consultar comisiones y comprobantes

  Scenario: Flujo Principal — Administrador consulta comisiones y descarga un comprobante
    Given el Administrador de la Plataforma Diego Salazar Vindas abrió la opción de comisiones y comprobantes
    And existen tres servicios en estado "Completado": SRV-0103 (Flete, tarifa final ₡35 000, comisión ₡3 500, fecha 2026-09-03), SRV-0110 (Limpieza de tanque séptico, tarifa final ₡60 000, comisión ₡6 000, fecha 2026-09-08) y SRV-0121 (Reparación de urgencia, tarifa final ₡25 000, comisión ₡2 500, fecha 2026-09-12)
    When indica el rango del 2026-09-01 al 2026-09-15
    And selecciona el servicio SRV-0103
    And descarga su comprobante
    Then el sistema mostró los servicios SRV-0103, SRV-0110 y SRV-0121 con su categoría, tarifa final, comisión y fecha
    And el total de comisiones del rango fue ₡12 000
    And el comprobante muestra la categoría "Flete", la tarifa final ₡35 000, la comisión ₡3 500 y la fecha 2026-09-03
    And el Administrador obtiene el archivo digital del comprobante de SRV-0103

  Scenario: FA-01 — No hay servicios completados en el rango
    Given el Administrador de la Plataforma Diego Salazar Vindas abrió la opción de comisiones y comprobantes
    And no existe ningún servicio en estado "Completado" entre el 2026-08-01 y el 2026-08-15
    When indica el rango del 2026-08-01 al 2026-08-15
    Then el sistema informa que no hay servicios completados en ese rango
    And el total de comisiones mostrado es ₡0

  Scenario: FA-02 — Rango de fechas inválido
    Given el Administrador de la Plataforma Diego Salazar Vindas abrió la opción de comisiones y comprobantes
    When indica la fecha de inicio 2026-09-15 y la fecha de fin 2026-09-01
    Then el sistema no muestra resultados
    And el sistema informa que la fecha de inicio no puede ser posterior a la fecha de fin

  Scenario: FA-03 — Cliente consulta su comprobante
    Given el servicio SRV-0103 de la categoría "Flete", con tarifa final ₡35 000 y comisión ₡3 500, se completó el 2026-09-03
    And María Fernanda Solano Mora participó en SRV-0103 como Cliente
    When María Fernanda abre el servicio SRV-0103
    And descarga el comprobante
    Then el comprobante muestra la categoría "Flete", la tarifa final ₡35 000, la comisión ₡3 500 y la fecha 2026-09-03
    And María Fernanda obtiene el archivo digital del comprobante

  Scenario: FA-03 — Prestador de Servicio consulta su comprobante
    Given el servicio SRV-0103 de la categoría "Flete", con tarifa final ₡35 000 y comisión ₡3 500, se completó el 2026-09-03
    And Óscar Ureña Barrantes participó en SRV-0103 como Prestador de Servicio
    When Óscar abre el servicio SRV-0103
    And descarga el comprobante
    Then el comprobante muestra la categoría "Flete", la tarifa final ₡35 000, la comisión ₡3 500 y la fecha 2026-09-03
    And Óscar obtiene el archivo digital del comprobante

  Scenario: FA-04 — El servicio consultado no está en estado "Completado"
    Given el Administrador de la Plataforma Diego Salazar Vindas abrió la opción de comisiones y comprobantes
    And el servicio SRV-0142 está en estado "Cancelado"
    When ingresa el código de servicio SRV-0142
    Then el sistema informa que el servicio SRV-0142 no tiene comisión ni comprobante porque no está en estado "Completado"
    And no se muestra ningún comprobante
