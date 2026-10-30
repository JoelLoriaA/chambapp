# Diagrama de contexto

El siguiente diagrama modela el ecosistema de información en torno a **ChambApp**, visualizado como una caja negra.

*Nota sobre las entidades:* `Cliente`, `Prestador de Servicio`, `Administrador de la Plataforma` y `Tiempo` corresponden a los actores documentados del sistema. El `Procesador de Pagos` figura como la entidad externa responsable de las operaciones financieras, según los requerimientos de la plataforma (CU-15, CU-16, CU-17).

![Diagrama de Contexto de ChambApp](diagrama-de-contexto.png)

*Fuente editable: [diagrama-de-contexto.mmd](diagrama-de-contexto.mmd)*


## Matriz de flujos de datos del diagrama de contexto

La siguiente tabla detalla los flujos de información que entran y salen de **ChambApp**, indicando la entidad de origen, la entidad de destino, el dato o conjunto de datos intercambiado y el caso de uso asociado que lo justifica.

| Origen | Destino | Flujo (Dato) | Caso de Uso asociado |
|---|---|---|---|
| Cliente | ChambApp | Credenciales | CU-08, CU-09 |
| Cliente | ChambApp | Solicitud | CU-01 |
| Cliente | ChambApp | Calificación | CU-06 |
| ChambApp | Cliente | Tarifa | CU-01 |
| ChambApp | Cliente | Notificación | CU-05 |
| ChambApp | Cliente | Comprobante | CU-13 |
| Tiempo | ChambApp | Señal de liquidación semanal | CU-17 |
| Prestador de Servicio | ChambApp | Credenciales | CU-02, CU-09 |
| Prestador de Servicio | ChambApp | Perfil | CU-02 |
| Prestador de Servicio | ChambApp | Disponibilidad | CU-14 |
| Prestador de Servicio | ChambApp | Tarifa | CU-03 |
| Prestador de Servicio | ChambApp | Estado del servicio | CU-05 |
| ChambApp | Prestador de Servicio | Resultado de la verificación | CU-10 |
| ChambApp | Prestador de Servicio | Solicitudes | CU-03 |
| ChambApp | Prestador de Servicio | Liquidación | CU-17 |
| Administrador de la Plataforma | ChambApp | Credenciales | CU-09 |
| Administrador de la Plataforma | ChambApp | Resultado de la verificación | CU-10 |
| Administrador de la Plataforma | ChambApp | Categorías | CU-11 |
| Administrador de la Plataforma | ChambApp | Rango de fechas y categoría | CU-07 |
| ChambApp | Administrador de la Plataforma | Pendientes | CU-10 |
| ChambApp | Administrador de la Plataforma | Catálogo | CU-11 |
| ChambApp | Administrador de la Plataforma | Comisiones | CU-07 |
| ChambApp | Procesador de Pagos | Solicitud de reserva | CU-16 |
| ChambApp | Procesador de Pagos | Orden de cobro | CU-16 |
| ChambApp | Procesador de Pagos | Orden de liberación | CU-15, CU-16 |
| ChambApp | Procesador de Pagos | Orden de transferencia | CU-17 |
| Procesador de Pagos | ChambApp | Referencia tarjeta | CU-16 |
| Procesador de Pagos | ChambApp | Aprobación | CU-16 |
| Procesador de Pagos | ChambApp | Confirmación | CU-15, CU-16 |
| Procesador de Pagos | ChambApp | Resultado | CU-17 |