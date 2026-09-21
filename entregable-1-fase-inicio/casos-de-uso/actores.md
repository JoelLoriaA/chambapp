# Actores del Sistema — ChambApp

Los nombres de los actores coinciden con la tabla de actores definida en la Fase 0. Los casos de uso asociados coinciden con el diagrama de casos de uso y con el detalle de cada caso de uso.

## Cliente
**Rol respecto al sistema:** propietario o inquilino de vivienda, o pequeña empresa en Costa Rica, que necesita contratar un servicio de limpieza de tanque séptico, flete o reparación de urgencia. Publica solicitudes, ve la tarifa estimada, selecciona y confirma al prestador, sigue el estado del servicio, califica al prestador y accede a su comprobante.

**Casos de uso asociados:**

| Caso de uso | Participación |
|-------------|---------------|
| CU-01: Publicar solicitud de servicio | Primario |
| CU-03: Responder a solicitud disponible | Secundario |
| CU-04: Seleccionar y confirmar prestador | Primario |
| CU-05: Seguir estado del servicio | Primario |
| CU-06: Calificar servicio recibido | Primario |
| CU-07: Consultar comisiones y comprobantes | Secundario |

## Prestador de Servicio
**Rol respecto al sistema:** persona o empresa independiente que ofrece limpieza de tanque séptico, fletes con cajón de capacidad media o reparaciones de urgencia. Registra su perfil, recibe y responde solicitudes, ejecuta el servicio, actualiza su estado y accede a su comprobante.

**Casos de uso asociados:**

| Caso de uso | Participación |
|-------------|---------------|
| CU-02: Registrar perfil de prestador | Primario |
| CU-03: Responder a solicitud disponible | Primario |
| CU-04: Seleccionar y confirmar prestador | Secundario |
| CU-05: Seguir estado del servicio | Primario |
| CU-07: Consultar comisiones y comprobantes | Secundario |

## Administrador de la Plataforma
**Rol respecto al sistema:** persona responsable de la operación de ChambApp. Verifica prestadores, configura tarifas y consulta comisiones. En el alcance de este entregable solo se especifica la consulta de las comisiones cobradas por los servicios completados y de sus comprobantes de transacción (RF-08).

**Casos de uso asociados:**

| Caso de uso | Participación |
|-------------|---------------|
| CU-07: Consultar comisiones y comprobantes | Primario |

---

**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-09-18
