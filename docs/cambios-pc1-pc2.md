# Cambios del PC1 al PC2

Registro de cómo se atendió cada observación del resultado del Entregable 1
(PC1). Cada fila indica qué se cambió y en qué archivos.

## Observaciones prioritarias

| # | Observación del PC1 | Qué se cambió | Archivo(s) |
| --- | --- | --- | --- |
| 1 | Problema: agregar casos concretos, aunque sean hipotéticos, que sostengan cada problema planteado. | Pendiente | Pendiente |
| 2 | Requerimientos funcionales: se limitan al núcleo del problema y dejan agujeros en la trama (registro del cliente, identidad y confiabilidad del prestador, origen de las categorías y su tarifa base, historial de servicios). | Se agregaron los requerimientos que cubren lo que el núcleo daba por hecho: registro de cuenta del cliente (RF-09), inicio de sesión (RF-10), verificación del prestador a cargo del Administrador de la Plataforma (RF-11), mantenimiento de las categorías de servicio con su tarifa mínima, su tarifa máxima y su porcentaje de comisión (RF-12), historial de servicios (RF-13) y respuesta del prestador a una solicitud (RF-15). Se ajustaron los existentes: RF-01 exige Cliente con sesión iniciada y toma las categorías de RF-12; RF-02 pide los datos de identidad del prestador, la fotografía de su documento y su fotografía de perfil, y deja el perfil pendiente de verificación; RF-03 notifica solo a prestadores con perfil activo; RF-04 muestra el rango de tarifa de la categoría en lugar de un cálculo por distancia. | [RF-01](02-requerimientos/funcionales/RF-01-publicar-solicitud-de-servicio.md), [RF-02](02-requerimientos/funcionales/RF-02-registrar-perfil-de-prestador.md), [RF-03](02-requerimientos/funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md), [RF-04](02-requerimientos/funcionales/RF-04-mostrar-tarifa-estimada.md), [RF-09](02-requerimientos/funcionales/RF-09-registrar-cuenta-de-cliente.md), [RF-10](02-requerimientos/funcionales/RF-10-iniciar-sesion.md), [RF-11](02-requerimientos/funcionales/RF-11-verificar-prestador.md), [RF-12](02-requerimientos/funcionales/RF-12-mantener-categorias-de-servicio.md), [RF-13](02-requerimientos/funcionales/RF-13-consultar-historial-de-servicios.md), [RF-15](02-requerimientos/funcionales/RF-15-responder-a-solicitud-de-servicio.md) |
| 3 | Relación entre RF y casos de uso: es casi uno a uno, un RF debería desglosarse en más de un caso de uso. | Se desglosaron los requerimientos en más de un caso de uso: RF-02 se atiende con CU-02 y CU-14 (Editar disponibilidad), RF-06 con CU-05 y CU-15 (Cancelar servicio), y RF-04 con CU-01 y CU-03. CU-01 y CU-03 atienden dos requerimientos cada uno. Los requerimientos nuevos originan los casos de uso CU-08 a CU-12. | [trazabilidad-rf-cu.md](02-requerimientos/trazabilidad-rf-cu.md) |
| 4 | Actores: el Administrador de la Plataforma se siente forzado, su única responsabilidad no forma parte del problema inicial. | Pendiente | Pendiente |
| 5 | CU-01 Publicar solicitud de servicio: la única precondición es tener la aplicación instalada, y no se aclara de dónde salen las categorías ni la tarifa base. | Pendiente | Pendiente |
| 6 | CU-02 Registrar perfil de prestador: el flujo no pide nombre ni identidad, aunque la visión promete prestadores verificados. | Pendiente | Pendiente |
| 7 | CU-04 Seleccionar y confirmar prestador: el nombre junta dos acciones, buscar un concepto que agrupe ambas y actualizarlo en todos los artefactos. | El concepto que agrupa las dos acciones es "Contratar prestador". Se renombró RF-05 y se actualizó el nombre en las tablas de trazabilidad, en el índice y en RS-02. | [RF-05](02-requerimientos/funcionales/RF-05-contratar-prestador.md), [trazabilidad-rf-cu.md](02-requerimientos/trazabilidad-rf-cu.md), [README.md](README.md) |
| 8 | CU-07 y la comisión de RF-08: se salen del alcance, sacarlos o fundamentar la necesidad en la descripción del problema. | Pendiente | Pendiente |

## Recomendaciones

Las recomendaciones no afectan la nota del PC1. Se registran las que el grupo
decidió adoptar.

| # | Recomendación del PC1 | Qué se cambió | Archivo(s) |
| --- | --- | --- | --- |
| R1 | BPMN: corregir las inconsistencias técnicas (una sola piscina sin flujos de mensaje). | Pendiente | Pendiente |
| R2 | Requerimientos suplementarios: reemplazar RS-01 (disponibilidad) por un RS de seguridad, identificación y autenticación de clientes y prestadores. | Se adoptó. RS-01 queda con estatus Deprecado y lo reemplaza RS-03, de identificación y autenticación de clientes y prestadores, con seis condiciones verificables. De RS-03 se derivan RF-09, RF-10 y RF-11. | [RS-01](02-requerimientos/suplementarios/RS-01-disponibilidad-operativa-de-la-plataforma.md), [RS-03](02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md) |
| R3 | Escenarios de prueba: trasladar algunos al planteamiento del problema como casos concretos. | Pendiente | Pendiente |

## Otros cambios

Cambios que no responden a una observación, por ejemplo requerimientos que
aparecieron o cambiaron durante el diseño.

| # | Motivo | Qué se cambió | Archivo(s) |
| --- | --- | --- | --- |
| O1 | Estructura del repositorio pedida en el enunciado del PC2. | Los artefactos del PC1 se trasladaron a `docs/`, con un archivo por requerimiento, por caso de uso y por conjunto de escenarios, y se actualizaron los enlaces. El documento `entregable-1.md` se dividió en `problema-y-vision.md`, las dos tablas de trazabilidad y el índice. | [README.md](README.md), [01-inicio/](01-inicio/), [02-requerimientos/](02-requerimientos/), [03-casos-de-uso/](03-casos-de-uso/), [04-pruebas/](04-pruebas/) |
| O2 | Revisión de los requerimientos funcionales existentes contra los criterios de redacción del curso. | Se reemplazó el término vago "inmediatamente" por un plazo medible (RF-07), se unificó "zona de cobertura" (RF-03), se retiraron las referencias a decisiones de implementación de las soluciones propuestas, y los documentos de referencia y la descripción del problema pasaron a ser enlaces. | [RF-01](02-requerimientos/funcionales/RF-01-publicar-solicitud-de-servicio.md), [RF-02](02-requerimientos/funcionales/RF-02-registrar-perfil-de-prestador.md), [RF-03](02-requerimientos/funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md), [RF-04](02-requerimientos/funcionales/RF-04-mostrar-tarifa-estimada.md), [RF-05](02-requerimientos/funcionales/RF-05-contratar-prestador.md), [RF-06](02-requerimientos/funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md), [RF-07](02-requerimientos/funcionales/RF-07-calificar-al-prestador.md) |
| O3 | Corrección de la categoría FURPS+ y de los requerimientos implicados de RS-02. | La categoría pasó de Fiabilidad a Funcionalidad, que es donde FURPS+ ubica la seguridad, y los requerimientos funcionales implicados ahora indican sus casos de uso. | [RS-02](02-requerimientos/suplementarios/RS-02-privacidad-y-retencion-de-contacto-hasta-confirmacion.md) |
