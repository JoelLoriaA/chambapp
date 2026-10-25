# Trazabilidad RF → CU → escenario de prueba

Cada requerimiento funcional se atiende con al menos un caso de uso, y cada
caso de uso tiene su archivo de escenarios de prueba en Gherkin.

## Por requerimiento funcional

| RF | Título | Problema | Casos de uso que lo atienden |
|----|--------|----------|------------------------------|
| [RF-01](funcionales/RF-01-publicar-solicitud-de-servicio.md) | Publicar solicitud de servicio | Problema 1 | [CU-01](../03-casos-de-uso/CU-01-publicar-solicitud-de-servicio.md) |
| [RF-02](funcionales/RF-02-registrar-perfil-de-prestador.md) | Registrar perfil de prestador | Problema 1 | [CU-02](../03-casos-de-uso/CU-02-registrar-perfil-de-prestador.md), [CU-14](../03-casos-de-uso/CU-14-editar-disponibilidad.md) |
| [RF-03](funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md) | Notificar solicitudes a prestadores disponibles | Problema 1 | [CU-03](../03-casos-de-uso/CU-03-responder-a-solicitud-disponible.md) |
| [RF-04](funcionales/RF-04-mostrar-tarifa-estimada.md) | Mostrar tarifa estimada | Problema 2 | [CU-01](../03-casos-de-uso/CU-01-publicar-solicitud-de-servicio.md), [CU-03](../03-casos-de-uso/CU-03-responder-a-solicitud-disponible.md) |
| [RF-05](funcionales/RF-05-contratar-prestador.md) | Contratar prestador | Problema 3 | [CU-04](../03-casos-de-uso/CU-04-seleccionar-y-confirmar-prestador.md) |
| [RF-06](funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md) | Registrar y mostrar estado del servicio | Problema 2 | [CU-05](../03-casos-de-uso/CU-05-seguir-estado-del-servicio.md), [CU-15](../03-casos-de-uso/CU-15-cancelar-servicio.md) |
| [RF-07](funcionales/RF-07-calificar-al-prestador.md) | Calificar al prestador | Problema 1 | [CU-06](../03-casos-de-uso/CU-06-calificar-servicio-recibido.md) |
| [RF-08](funcionales/RF-08-generar-comprobante-del-servicio.md) | Generar comprobante del servicio | Problema 2 | [CU-13](../03-casos-de-uso/CU-13-consultar-comprobante-del-servicio.md) |
| [RF-09](funcionales/RF-09-registrar-cuenta-de-cliente.md) | Registrar cuenta de cliente | Problema 1 | [CU-08](../03-casos-de-uso/CU-08-registrar-cuenta-de-cliente.md) |
| [RF-10](funcionales/RF-10-iniciar-sesion.md) | Iniciar sesión | Problema 1 | [CU-09](../03-casos-de-uso/CU-09-iniciar-sesion.md) |
| [RF-11](funcionales/RF-11-verificar-prestador.md) | Verificar prestador | Problema 1 | [CU-10](../03-casos-de-uso/CU-10-verificar-prestador.md) |
| [RF-12](funcionales/RF-12-mantener-categorias-de-servicio.md) | Mantener categorías de servicio | Problema 2 | [CU-11](../03-casos-de-uso/CU-11-mantener-categorias-de-servicio.md) |
| [RF-13](funcionales/RF-13-consultar-historial-de-servicios.md) | Consultar historial de servicios | Problema 2 | [CU-12](../03-casos-de-uso/CU-12-consultar-historial-de-servicios.md) |
| [RF-14](funcionales/RF-14-calcular-comision-de-la-plataforma.md) | Calcular comisión de la plataforma | Problema 4 | [CU-07](../03-casos-de-uso/CU-07-consultar-comisiones-y-comprobantes.md) |
| [RF-15](funcionales/RF-15-responder-a-solicitud-de-servicio.md) | Responder a solicitud de servicio | Problema 1, Problema 2 | [CU-03](../03-casos-de-uso/CU-03-responder-a-solicitud-disponible.md) |
| [RF-16](funcionales/RF-16-pagar-servicio.md) | Pagar servicio | Problema 2, Problema 4 | [CU-16](../03-casos-de-uso/CU-16-pagar-servicio.md) |
| [RF-17](funcionales/RF-17-liquidar-ganancias-al-prestador.md) | Liquidar ganancias al prestador | Problema 4 | [CU-17](../03-casos-de-uso/CU-17-liquidar-ganancias-al-prestador.md) |

## Por caso de uso

| Caso de uso | Nombre | RF que atiende | Escenarios de prueba | Flujos cubiertos |
|-------------|--------|----------------|----------------------|------------------|
| [CU-01](../03-casos-de-uso/CU-01-publicar-solicitud-de-servicio.md) | Publicar solicitud de servicio | [RF-01](funcionales/RF-01-publicar-solicitud-de-servicio.md), [RF-04](funcionales/RF-04-mostrar-tarifa-estimada.md) | [CU-01-publicar-solicitud-de-servicio.feature](../04-pruebas/CU-01-publicar-solicitud-de-servicio.feature) | Principal, FA-01, FA-02, FA-03 |
| [CU-02](../03-casos-de-uso/CU-02-registrar-perfil-de-prestador.md) | Registrar perfil de prestador | [RF-02](funcionales/RF-02-registrar-perfil-de-prestador.md) | [CU-02-registrar-perfil-de-prestador.feature](../04-pruebas/CU-02-registrar-perfil-de-prestador.feature) | Principal, FA-01, FA-02, FA-03 |
| [CU-03](../03-casos-de-uso/CU-03-responder-a-solicitud-disponible.md) | Responder a solicitud disponible | [RF-03](funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md), [RF-04](funcionales/RF-04-mostrar-tarifa-estimada.md), [RF-15](funcionales/RF-15-responder-a-solicitud-de-servicio.md) | [CU-03-responder-a-solicitud-disponible.feature](../04-pruebas/CU-03-responder-a-solicitud-disponible.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| [CU-04](../03-casos-de-uso/CU-04-seleccionar-y-confirmar-prestador.md) | Contratar prestador | [RF-05](funcionales/RF-05-contratar-prestador.md) | [CU-04-seleccionar-y-confirmar-prestador.feature](../04-pruebas/CU-04-seleccionar-y-confirmar-prestador.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| [CU-05](../03-casos-de-uso/CU-05-seguir-estado-del-servicio.md) | Seguir estado del servicio | [RF-06](funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md) | [CU-05-seguir-estado-del-servicio.feature](../04-pruebas/CU-05-seguir-estado-del-servicio.feature) | Principal (tres cambios de estado), FA-01, FA-02, FA-03 |
| [CU-06](../03-casos-de-uso/CU-06-calificar-servicio-recibido.md) | Calificar servicio recibido | [RF-07](funcionales/RF-07-calificar-al-prestador.md) | [CU-06-calificar-servicio-recibido.feature](../04-pruebas/CU-06-calificar-servicio-recibido.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| [CU-07](../03-casos-de-uso/CU-07-consultar-comisiones-y-comprobantes.md) | Consultar comisiones | [RF-14](funcionales/RF-14-calcular-comision-de-la-plataforma.md) | [CU-07-consultar-comisiones-y-comprobantes.feature](../04-pruebas/CU-07-consultar-comisiones-y-comprobantes.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| [CU-08](../03-casos-de-uso/CU-08-registrar-cuenta-de-cliente.md) | Registrar cuenta de cliente | [RF-09](funcionales/RF-09-registrar-cuenta-de-cliente.md) | [CU-08-registrar-cuenta-de-cliente.feature](../04-pruebas/CU-08-registrar-cuenta-de-cliente.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| [CU-09](../03-casos-de-uso/CU-09-iniciar-sesion.md) | Iniciar sesión | [RF-10](funcionales/RF-10-iniciar-sesion.md) | [CU-09-iniciar-sesion.feature](../04-pruebas/CU-09-iniciar-sesion.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| [CU-10](../03-casos-de-uso/CU-10-verificar-prestador.md) | Verificar prestador | [RF-11](funcionales/RF-11-verificar-prestador.md) | [CU-10-verificar-prestador.feature](../04-pruebas/CU-10-verificar-prestador.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| [CU-11](../03-casos-de-uso/CU-11-mantener-categorias-de-servicio.md) | Mantener categorías de servicio | [RF-12](funcionales/RF-12-mantener-categorias-de-servicio.md) | [CU-11-mantener-categorias-de-servicio.feature](../04-pruebas/CU-11-mantener-categorias-de-servicio.feature) | Principal, FA-01, FA-02, FA-03, FA-04, FA-05 |
| [CU-12](../03-casos-de-uso/CU-12-consultar-historial-de-servicios.md) | Consultar historial de servicios | [RF-13](funcionales/RF-13-consultar-historial-de-servicios.md) | [CU-12-consultar-historial-de-servicios.feature](../04-pruebas/CU-12-consultar-historial-de-servicios.feature) | Principal, FA-01, FA-02 |
| [CU-13](../03-casos-de-uso/CU-13-consultar-comprobante-del-servicio.md) | Consultar comprobante del servicio | [RF-08](funcionales/RF-08-generar-comprobante-del-servicio.md) | [CU-13-consultar-comprobante-del-servicio.feature](../04-pruebas/CU-13-consultar-comprobante-del-servicio.feature) | Principal, FA-01, FA-02, FA-03 |
| [CU-14](../03-casos-de-uso/CU-14-editar-disponibilidad.md) | Editar disponibilidad | [RF-02](funcionales/RF-02-registrar-perfil-de-prestador.md) | [CU-14-editar-disponibilidad.feature](../04-pruebas/CU-14-editar-disponibilidad.feature) | Principal, FA-01, FA-02, FA-03 |
| [CU-15](../03-casos-de-uso/CU-15-cancelar-servicio.md) | Cancelar servicio | [RF-06](funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md) | [CU-15-cancelar-servicio.feature](../04-pruebas/CU-15-cancelar-servicio.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| [CU-16](../03-casos-de-uso/CU-16-pagar-servicio.md) | Pagar servicio | [RF-16](funcionales/RF-16-pagar-servicio.md) | [CU-16-pagar-servicio.feature](../04-pruebas/CU-16-pagar-servicio.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| [CU-17](../03-casos-de-uso/CU-17-liquidar-ganancias-al-prestador.md) | Liquidar ganancias al prestador | [RF-17](funcionales/RF-17-liquidar-ganancias-al-prestador.md) | [CU-17-liquidar-ganancias-al-prestador.feature](../04-pruebas/CU-17-liquidar-ganancias-al-prestador.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
