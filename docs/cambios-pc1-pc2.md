# Cambios del PC1 al PC2

Registro de cómo se atendió cada observación del resultado del Entregable 1
(PC1). Cada fila indica qué se cambió y en qué archivos.

## Observaciones prioritarias

| # | Observación del PC1 | Qué se cambió | Archivo(s) |
| --- | --- | --- | --- |
| 1 | Problema: agregar casos concretos, aunque sean hipotéticos, que sostengan cada problema planteado. | Pendiente | Pendiente |
| 2 | Requerimientos funcionales: se limitan al núcleo del problema y dejan agujeros en la trama (registro del cliente, identidad y confiabilidad del prestador, origen de las categorías y su tarifa base, historial de servicios). | Pendiente | Pendiente |
| 3 | Relación entre RF y casos de uso: es casi uno a uno, un RF debería desglosarse en más de un caso de uso. | Pendiente | Pendiente |
| 4 | Actores: el Administrador de la Plataforma se siente forzado, su única responsabilidad no forma parte del problema inicial. | Pendiente | Pendiente |
| 5 | CU-01 Publicar solicitud de servicio: la única precondición es tener la aplicación instalada, y no se aclara de dónde salen las categorías ni la tarifa base. | Pendiente | Pendiente |
| 6 | CU-02 Registrar perfil de prestador: el flujo no pide nombre ni identidad, aunque la visión promete prestadores verificados. | Pendiente | Pendiente |
| 7 | CU-04 Seleccionar y confirmar prestador: el nombre junta dos acciones, buscar un concepto que agrupe ambas y actualizarlo en todos los artefactos. | Pendiente | Pendiente |
| 8 | CU-07 y la comisión de RF-08: se salen del alcance, sacarlos o fundamentar la necesidad en la descripción del problema. | Pendiente | Pendiente |

## Recomendaciones

Las recomendaciones no afectan la nota del PC1. Se registran las que el grupo
decidió adoptar.

| # | Recomendación del PC1 | Qué se cambió | Archivo(s) |
| --- | --- | --- | --- |
| R1 | BPMN: corregir las inconsistencias técnicas (una sola piscina sin flujos de mensaje). | Pendiente | Pendiente |
| R2 | Requerimientos suplementarios: reemplazar RS-01 (disponibilidad) por un RS de seguridad, identificación y autenticación de clientes y prestadores. | Pendiente | Pendiente |
| R3 | Escenarios de prueba: trasladar algunos al planteamiento del problema como casos concretos. | Pendiente | Pendiente |

## Otros cambios

Cambios que no responden a una observación, por ejemplo requerimientos que
aparecieron o cambiaron durante el diseño.

| # | Motivo | Qué se cambió | Archivo(s) |
| --- | --- | --- | --- |
| O1 | Estructura del repositorio pedida en el enunciado del PC2. | Los artefactos del PC1 se trasladaron a `docs/`, con un archivo por requerimiento, por caso de uso y por conjunto de escenarios, y se actualizaron los enlaces. El documento `entregable-1.md` se dividió en `problema-y-vision.md`, las dos tablas de trazabilidad y el índice. | [README.md](README.md), [01-inicio/](01-inicio/), [02-requerimientos/](02-requerimientos/), [03-casos-de-uso/](03-casos-de-uso/), [04-pruebas/](04-pruebas/) |
