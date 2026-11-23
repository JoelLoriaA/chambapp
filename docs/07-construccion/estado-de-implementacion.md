# Estado de implementación

Estado de los casos de uso de ChambApp al cierre del PC3. El núcleo del sistema lo propuso el grupo y lo aprobó el profesor en consultoría; los demás casos de uso quedan para una entrega posterior.

## Núcleo del sistema

El núcleo cubre el ciclo completo de un servicio con pago en efectivo: el cliente publica una solicitud, el prestador responde, el cliente contrata y ambos siguen el servicio hasta completarlo. Incluye además el registro y el inicio de sesión, la verificación de prestadores y el mantenimiento de categorías, que son la base para que ese ciclo funcione.

Quedan fuera el pago con tarjeta ([CU-16](../03-casos-de-uso/CU-16-pagar-servicio.md)) y la liquidación al prestador ([CU-17](../03-casos-de-uso/CU-17-liquidar-ganancias-al-prestador.md)), porque el núcleo trabaja solo con efectivo, y los casos de uso que dependen de un servicio ya completado (calificación, historial, comprobante, comisiones, disponibilidad y cancelación del servicio).

## Checklist

Estados: **Implementado** (todos sus flujos funcionan de punta a punta), **Parcial** (funciona el flujo principal y parte de los alternos) y **No implementado**.

| CU | Nombre | Núcleo | Estado | Avance | Observaciones | Issue |
|----|--------|--------|--------|--------|---------------|-------|
| [CU-01](../03-casos-de-uso/CU-01-publicar-solicitud-de-servicio.md) | Publicar solicitud de servicio | Sí | Implementado | 100 % | Pago solo en efectivo; la tarjeta llega con CU-16 | [#11](https://github.com/JoelLoriaA/chambapp-if6100/issues/11) |
| [CU-02](../03-casos-de-uso/CU-02-registrar-perfil-de-prestador.md) | Registrar perfil de prestador | Sí | Parcial | 85 % | Flujo principal, FA-01, FA-02 y FA-04, con la regla de coincidencia de RF-03. Sin fotografías (brecha 12), solo cédula física (brecha 13) y sin disponibilidad horaria (CU-14, brecha 5) | [#12](https://github.com/JoelLoriaA/chambapp-if6100/issues/12) |
| [CU-03](../03-casos-de-uso/CU-03-responder-a-solicitud-disponible.md) | Responder a solicitud disponible | Sí | Parcial | 85 % | Flujo principal y FA-01 a FA-05, con la regla de coincidencia de RF-03 (categoría, cantón y perfil activo) desde el CU-02 (brecha 6, cubierta). El saldo pendiente mayor a ₡30 000 depende de CU-17 (brecha 7) | [#13](https://github.com/JoelLoriaA/chambapp-if6100/issues/13) |
| [CU-04](../03-casos-de-uso/CU-04-contratar-prestador.md) | Contratar prestador | Sí | Implementado | 100 % | Disponibilidad provisional hasta CU-14 | [#14](https://github.com/JoelLoriaA/chambapp-if6100/issues/14) |
| [CU-05](../03-casos-de-uso/CU-05-seguir-estado-del-servicio.md) | Seguir estado del servicio | Sí | Implementado | 100 % | "Cancelar servicio" lleva a CU-15 y "Calificar servicio" a CU-06, ambos fuera del núcleo | [#15](https://github.com/JoelLoriaA/chambapp-if6100/issues/15) |
| [CU-06](../03-casos-de-uso/CU-06-calificar-servicio-recibido.md) | Calificar servicio recibido | No | No implementado | 0 % | | [#16](https://github.com/JoelLoriaA/chambapp-if6100/issues/16) |
| [CU-07](../03-casos-de-uso/CU-07-consultar-comisiones.md) | Consultar comisiones | No | No implementado | 0 % | | [#17](https://github.com/JoelLoriaA/chambapp-if6100/issues/17) |
| [CU-08](../03-casos-de-uso/CU-08-registrar-cuenta-de-cliente.md) | Registrar cuenta de cliente | Sí | Implementado | 100 % | Incluye el teléfono único | [#18](https://github.com/JoelLoriaA/chambapp-if6100/issues/18) |
| [CU-09](../03-casos-de-uso/CU-09-iniciar-sesion.md) | Iniciar sesión | Sí | Implementado | 100 % | El FA-04 (prestador pendiente o rechazado) llegó con el CU-02 | [#19](https://github.com/JoelLoriaA/chambapp-if6100/issues/19) |
| [CU-10](../03-casos-de-uso/CU-10-verificar-prestador.md) | Verificar prestador | Sí | Parcial | 85 % | Lista, revisión, aprobación y rechazo con motivo, con bloqueo de la decisión. Se revisan los datos declarados porque no hay fotografías (brecha 12), y el prestador ve el resultado en su perfil en lugar de recibir una notificación (brecha 14) | [#20](https://github.com/JoelLoriaA/chambapp-if6100/issues/20) |
| [CU-11](../03-casos-de-uso/CU-11-mantener-categorias-de-servicio.md) | Mantener categorías de servicio | Sí | Parcial | 85 % | Flujo principal, FA-02 (desactivar), FA-03, FA-04 y la cancelación de la desactivación; modificar (FA-01) queda diferido (brecha 9) | [#21](https://github.com/JoelLoriaA/chambapp-if6100/issues/21) |
| [CU-12](../03-casos-de-uso/CU-12-consultar-historial-de-servicios.md) | Consultar historial de servicios | No | No implementado | 0 % | | [#22](https://github.com/JoelLoriaA/chambapp-if6100/issues/22) |
| [CU-13](../03-casos-de-uso/CU-13-consultar-comprobante-del-servicio.md) | Consultar comprobante del servicio | No | No implementado | 0 % | Al completar un servicio se registra el evento; el comprobante queda diferido | [#23](https://github.com/JoelLoriaA/chambapp-if6100/issues/23) |
| [CU-14](../03-casos-de-uso/CU-14-editar-disponibilidad.md) | Editar disponibilidad | No | No implementado | 0 % | | [#24](https://github.com/JoelLoriaA/chambapp-if6100/issues/24) |
| [CU-15](../03-casos-de-uso/CU-15-cancelar-servicio.md) | Cancelar servicio | No | No implementado | 0 % | Existe la pantalla provisional a la que lleva CU-05 | [#25](https://github.com/JoelLoriaA/chambapp-if6100/issues/25) |
| [CU-16](../03-casos-de-uso/CU-16-pagar-servicio.md) | Pagar servicio | No | No implementado | 0 % | La comisión (RF-14) se registra con este caso de uso | [#26](https://github.com/JoelLoriaA/chambapp-if6100/issues/26) |
| [CU-17](../03-casos-de-uso/CU-17-liquidar-ganancias-al-prestador.md) | Liquidar ganancias al prestador | No | No implementado | 0 % | | [#27](https://github.com/JoelLoriaA/chambapp-if6100/issues/27) |

## Avance

| Alcance | Casos de uso | Avance |
|---------|--------------|--------|
| Núcleo | 9 | 93 % (promedio de los 9) |
| Sistema completo | 17 | 49 % (promedio de los 17) |

Los resultados de los escenarios de cada caso de uso están en [resultados de pruebas](../08-resultados-de-pruebas/resultados-pruebas.md).
