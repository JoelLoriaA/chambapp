# Actores del Sistema — ChambApp

Los nombres de los actores coinciden con la tabla de actores definida en la Fase 0. Los casos de uso asociados coinciden con el [diagrama de casos de uso](diagrama-casos-de-uso.puml) y con el detalle de cada caso de uso.

## Cliente
**Rol respecto al sistema:** propietario o inquilino de vivienda, o pequeña empresa en Costa Rica, que necesita contratar un servicio de limpieza de tanque séptico, flete o reparación de urgencia. Registra su cuenta e inicia sesión, publica solicitudes con su método de pago, ve la tarifa estimada de la categoría, contrata al prestador, sigue el estado del servicio, puede cancelarlo, paga el servicio, califica al prestador y consulta su historial y sus comprobantes.

**Casos de uso asociados:**

| Caso de uso | Participación |
|-------------|---------------|
| [CU-01](CU-01-publicar-solicitud-de-servicio.md): Publicar solicitud de servicio | Primario |
| [CU-03](CU-03-responder-a-solicitud-disponible.md): Responder a solicitud disponible | Secundario |
| [CU-04](CU-04-contratar-prestador.md): Contratar prestador | Primario |
| [CU-05](CU-05-seguir-estado-del-servicio.md): Seguir estado del servicio | Primario |
| [CU-06](CU-06-calificar-servicio-recibido.md): Calificar servicio recibido | Primario |
| [CU-08](CU-08-registrar-cuenta-de-cliente.md): Registrar cuenta de cliente | Primario |
| [CU-09](CU-09-iniciar-sesion.md): Iniciar sesión | Primario |
| [CU-12](CU-12-consultar-historial-de-servicios.md): Consultar historial de servicios | Primario |
| [CU-13](CU-13-consultar-comprobante-del-servicio.md): Consultar comprobante del servicio | Primario |
| [CU-15](CU-15-cancelar-servicio.md): Cancelar servicio | Primario |
| [CU-16](CU-16-pagar-servicio.md): Pagar servicio | Primario |

## Prestador de Servicio
**Rol respecto al sistema:** persona o empresa independiente que ofrece limpieza de tanque séptico, fletes con cajón de capacidad media o reparaciones de urgencia. Registra su perfil con sus datos de identidad, inicia sesión, edita su disponibilidad, recibe y responde solicitudes, ejecuta el servicio y actualiza su estado, puede cancelarlo, consulta su historial y sus comprobantes, y recibe sus liquidaciones semanales.

**Casos de uso asociados:**

| Caso de uso | Participación |
|-------------|---------------|
| [CU-02](CU-02-registrar-perfil-de-prestador.md): Registrar perfil de prestador | Primario |
| [CU-03](CU-03-responder-a-solicitud-disponible.md): Responder a solicitud disponible | Primario |
| [CU-04](CU-04-contratar-prestador.md): Contratar prestador | Secundario |
| [CU-05](CU-05-seguir-estado-del-servicio.md): Seguir estado del servicio | Primario |
| [CU-09](CU-09-iniciar-sesion.md): Iniciar sesión | Primario |
| [CU-12](CU-12-consultar-historial-de-servicios.md): Consultar historial de servicios | Primario |
| [CU-13](CU-13-consultar-comprobante-del-servicio.md): Consultar comprobante del servicio | Primario |
| [CU-14](CU-14-editar-disponibilidad.md): Editar disponibilidad | Primario |
| [CU-15](CU-15-cancelar-servicio.md): Cancelar servicio | Primario |
| [CU-17](CU-17-liquidar-ganancias-al-prestador.md): Liquidar ganancias al prestador | Secundario |

## Administrador de la Plataforma
**Rol respecto al sistema:** persona responsable de la operación de ChambApp. Verifica la identidad de los prestadores antes de que reciban solicitudes ([CU-10](CU-10-verificar-prestador.md)), que responde a la desconfianza hacia un prestador desconocido del Problema 1; mantiene las categorías de servicio con su tarifa mínima, su tarifa máxima y su porcentaje de comisión ([CU-11](CU-11-mantener-categorias-de-servicio.md)), de donde salen las categorías y la tarifa estimada que usan [CU-01](CU-01-publicar-solicitud-de-servicio.md) y [CU-03](CU-03-responder-a-solicitud-disponible.md); y consulta las comisiones de la plataforma ([CU-07](CU-07-consultar-comisiones.md)).

**Casos de uso asociados:**

| Caso de uso | Participación |
|-------------|---------------|
| [CU-07](CU-07-consultar-comisiones.md): Consultar comisiones | Primario |
| [CU-09](CU-09-iniciar-sesion.md): Iniciar sesión | Primario |
| [CU-10](CU-10-verificar-prestador.md): Verificar prestador | Primario |
| [CU-11](CU-11-mantener-categorias-de-servicio.md): Mantener categorías de servicio | Primario |

## Procesador de pagos
**Rol respecto al sistema:** sistema externo que conserva los datos de las tarjetas de los clientes. Reserva, cobra y libera el monto de la tarjeta ([CU-15](CU-15-cancelar-servicio.md), [CU-16](CU-16-pagar-servicio.md)) y transfiere las liquidaciones a la cuenta bancaria del Prestador de Servicio ([CU-17](CU-17-liquidar-ganancias-al-prestador.md)).

**Casos de uso asociados:**

| Caso de uso | Participación |
|-------------|---------------|
| [CU-15](CU-15-cancelar-servicio.md): Cancelar servicio | Secundario |
| [CU-16](CU-16-pagar-servicio.md): Pagar servicio | Secundario |
| [CU-17](CU-17-liquidar-ganancias-al-prestador.md): Liquidar ganancias al prestador | Secundario |

## Tiempo
**Rol respecto al sistema:** actor que inicia la liquidación semanal cada lunes a las 4:00 a. m. ([CU-17](CU-17-liquidar-ganancias-al-prestador.md)).

**Casos de uso asociados:**

| Caso de uso | Participación |
|-------------|---------------|
| [CU-17](CU-17-liquidar-ganancias-al-prestador.md): Liquidar ganancias al prestador | Primario |

---

**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-10-25
