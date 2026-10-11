# Trazabilidad RF → CU → escenario de prueba

Cada requerimiento funcional se atiende con al menos un caso de uso, y cada
caso de uso tiene su archivo de escenarios de prueba en Gherkin.

## Por requerimiento funcional

| RF | Título | Problema | Casos de uso que lo atienden |
|----|--------|----------|------------------------------|
| [RF-01](funcionales/RF-01-publicar-solicitud-de-servicio.md) | Publicar solicitud de servicio | Problema 1 | [CU-01](../03-casos-de-uso/CU-01-publicar-solicitud-de-servicio.md) |
| [RF-02](funcionales/RF-02-registrar-perfil-de-prestador.md) | Registrar perfil de prestador | Problema 1 | [CU-02](../03-casos-de-uso/CU-02-registrar-perfil-de-prestador.md) |
| [RF-03](funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md) | Notificar solicitudes a prestadores disponibles | Problema 1 | [CU-03](../03-casos-de-uso/CU-03-responder-a-solicitud-disponible.md) |
| [RF-04](funcionales/RF-04-mostrar-tarifa-estimada.md) | Mostrar tarifa estimada | Problema 2 | [CU-01](../03-casos-de-uso/CU-01-publicar-solicitud-de-servicio.md), [CU-03](../03-casos-de-uso/CU-03-responder-a-solicitud-disponible.md) |
| [RF-05](funcionales/RF-05-seleccionar-y-confirmar-prestador.md) | Seleccionar y confirmar prestador | Problema 3 | [CU-04](../03-casos-de-uso/CU-04-seleccionar-y-confirmar-prestador.md) |
| [RF-06](funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md) | Registrar y mostrar estado del servicio | Problema 2 | [CU-05](../03-casos-de-uso/CU-05-seguir-estado-del-servicio.md) |
| [RF-07](funcionales/RF-07-calificar-al-prestador.md) | Calificar al prestador | Problema 1 | [CU-06](../03-casos-de-uso/CU-06-calificar-servicio-recibido.md) |
| [RF-08](funcionales/RF-08-calcular-comision-y-generar-comprobante.md) | Calcular comisión y generar comprobante | Problema 2 | [CU-07](../03-casos-de-uso/CU-07-consultar-comisiones-y-comprobantes.md) |

## Por caso de uso

| Caso de uso | Nombre | RF que atiende | Escenarios de prueba | Flujos cubiertos |
|-------------|--------|----------------|----------------------|------------------|
| [CU-01](../03-casos-de-uso/CU-01-publicar-solicitud-de-servicio.md) | Publicar solicitud de servicio | [RF-01](funcionales/RF-01-publicar-solicitud-de-servicio.md), [RF-04](funcionales/RF-04-mostrar-tarifa-estimada.md) | [CU-01-publicar-solicitud-de-servicio.feature](../04-pruebas/CU-01-publicar-solicitud-de-servicio.feature) | Principal, FA-01, FA-02, FA-03 |
| [CU-02](../03-casos-de-uso/CU-02-registrar-perfil-de-prestador.md) | Registrar perfil de prestador | [RF-02](funcionales/RF-02-registrar-perfil-de-prestador.md) | [CU-02-registrar-perfil-de-prestador.feature](../04-pruebas/CU-02-registrar-perfil-de-prestador.feature) | Principal, FA-01, FA-02, FA-03 |
| [CU-03](../03-casos-de-uso/CU-03-responder-a-solicitud-disponible.md) | Responder a solicitud disponible | [RF-03](funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md), [RF-04](funcionales/RF-04-mostrar-tarifa-estimada.md) | [CU-03-responder-a-solicitud-disponible.feature](../04-pruebas/CU-03-responder-a-solicitud-disponible.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| [CU-04](../03-casos-de-uso/CU-04-seleccionar-y-confirmar-prestador.md) | Seleccionar y confirmar prestador | [RF-05](funcionales/RF-05-seleccionar-y-confirmar-prestador.md) | [CU-04-seleccionar-y-confirmar-prestador.feature](../04-pruebas/CU-04-seleccionar-y-confirmar-prestador.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| [CU-05](../03-casos-de-uso/CU-05-seguir-estado-del-servicio.md) | Seguir estado del servicio | [RF-06](funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md) | [CU-05-seguir-estado-del-servicio.feature](../04-pruebas/CU-05-seguir-estado-del-servicio.feature) | Principal (tres cambios de estado), FA-01, FA-02, FA-03 |
| [CU-06](../03-casos-de-uso/CU-06-calificar-servicio-recibido.md) | Calificar servicio recibido | [RF-07](funcionales/RF-07-calificar-al-prestador.md) | [CU-06-calificar-servicio-recibido.feature](../04-pruebas/CU-06-calificar-servicio-recibido.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| [CU-07](../03-casos-de-uso/CU-07-consultar-comisiones-y-comprobantes.md) | Consultar comisiones y comprobantes | [RF-08](funcionales/RF-08-calcular-comision-y-generar-comprobante.md) | [CU-07-consultar-comisiones-y-comprobantes.feature](../04-pruebas/CU-07-consultar-comisiones-y-comprobantes.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
