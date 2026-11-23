# Documentación de ChambApp

Índice de toda la documentación del proyecto. La cadena de trazabilidad que
conecta los artefactos es:

> proceso actual (BPMN) → problema → requerimiento funcional → caso de uso →
> escenario de prueba → issue → código

Los cambios hechos a los artefactos a partir de las observaciones recibidas
están en [cambios-pc1-pc2.md](cambios-pc1-pc2.md) (PC1) y
[cambios-pc2-pc3.md](cambios-pc2-pc3.md) (PC2).

## 01. Inicio

- [Descripción del problema y visión del sistema](01-inicio/problema-y-vision.md)
- [Diagrama de contexto](01-inicio/diagrama-de-contexto.md) (fuente: [diagrama-de-contexto.mmd](01-inicio/diagrama-de-contexto.mmd))
- [Modelado BPMN y trazabilidad BPMN → RF](01-inicio/bpmn/trazabilidad-bpmn-rf.md)

| Proceso | Fuente | Imagen |
|---------|--------|--------|
| Contratación de limpieza de tanque séptico | [proceso_septico.bpmn](01-inicio/bpmn/proceso_septico.bpmn) | [proceso_septico.png](01-inicio/bpmn/proceso_septico.png) |
| Contratación de flete con cajón | [proceso_fletes.bpmn](01-inicio/bpmn/proceso_fletes.bpmn) | [proceso_fletes.png](01-inicio/bpmn/proceso_fletes.png) |
| Contratación de reparación de urgencia | [proceso_emergencias.bpmn](01-inicio/bpmn/proceso_emergencias.bpmn) | [proceso_emergencias.png](01-inicio/bpmn/proceso_emergencias.png) |

## 02. Requerimientos

- [Trazabilidad RF → CU → escenario de prueba](02-requerimientos/trazabilidad-rf-cu.md)

### Funcionales

| Código | Título |
|--------|--------|
| [RF-01](02-requerimientos/funcionales/RF-01-publicar-solicitud-de-servicio.md) | Publicar solicitud de servicio |
| [RF-02](02-requerimientos/funcionales/RF-02-registrar-perfil-de-prestador.md) | Registrar perfil de prestador |
| [RF-03](02-requerimientos/funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md) | Notificar solicitudes a prestadores disponibles |
| [RF-04](02-requerimientos/funcionales/RF-04-mostrar-tarifa-estimada.md) | Mostrar tarifa estimada |
| [RF-05](02-requerimientos/funcionales/RF-05-contratar-prestador.md) | Contratar prestador |
| [RF-06](02-requerimientos/funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md) | Registrar y mostrar estado del servicio |
| [RF-07](02-requerimientos/funcionales/RF-07-calificar-al-prestador.md) | Calificar al prestador |
| [RF-08](02-requerimientos/funcionales/RF-08-generar-comprobante-del-servicio.md) | Generar comprobante del servicio |
| [RF-09](02-requerimientos/funcionales/RF-09-registrar-cuenta-de-cliente.md) | Registrar cuenta de cliente |
| [RF-10](02-requerimientos/funcionales/RF-10-iniciar-sesion.md) | Iniciar sesión |
| [RF-11](02-requerimientos/funcionales/RF-11-verificar-prestador.md) | Verificar prestador |
| [RF-12](02-requerimientos/funcionales/RF-12-mantener-categorias-de-servicio.md) | Mantener categorías de servicio |
| [RF-13](02-requerimientos/funcionales/RF-13-consultar-historial-de-servicios.md) | Consultar historial de servicios |
| [RF-14](02-requerimientos/funcionales/RF-14-calcular-comision-de-la-plataforma.md) | Calcular comisión de la plataforma |
| [RF-15](02-requerimientos/funcionales/RF-15-responder-a-solicitud-de-servicio.md) | Responder a solicitud de servicio |
| [RF-16](02-requerimientos/funcionales/RF-16-pagar-servicio.md) | Pagar servicio |
| [RF-17](02-requerimientos/funcionales/RF-17-liquidar-ganancias-al-prestador.md) | Liquidar ganancias al prestador |

### Suplementarios

| Código | Título | Categoría FURPS+ | Estatus |
|--------|--------|------------------|---------|
| [RS-01](02-requerimientos/suplementarios/RS-01-disponibilidad-operativa-de-la-plataforma.md) | Disponibilidad operativa de la plataforma | Fiabilidad, disponibilidad | Deprecado |
| [RS-02](02-requerimientos/suplementarios/RS-02-privacidad-y-retencion-de-contacto-hasta-confirmacion.md) | Privacidad y retención de contacto hasta confirmación | Funcionalidad, seguridad | Aceptado |
| [RS-03](02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md) | Identificación y autenticación de clientes y prestadores | Funcionalidad, seguridad | Aceptado |

## 03. Casos de uso

- [Actores](03-casos-de-uso/actores.md)
- [Diagrama de casos de uso](03-casos-de-uso/diagrama-casos-de-uso.png) (fuente: [diagrama-casos-de-uso.puml](03-casos-de-uso/diagrama-casos-de-uso.puml))

| Código | Nombre | Actor principal |
|--------|--------|-----------------|
| [CU-01](03-casos-de-uso/CU-01-publicar-solicitud-de-servicio.md) | Publicar solicitud de servicio | Cliente |
| [CU-02](03-casos-de-uso/CU-02-registrar-perfil-de-prestador.md) | Registrar perfil de prestador | Prestador de Servicio |
| [CU-03](03-casos-de-uso/CU-03-responder-a-solicitud-disponible.md) | Responder a solicitud disponible | Prestador de Servicio |
| [CU-04](03-casos-de-uso/CU-04-contratar-prestador.md) | Contratar prestador | Cliente |
| [CU-05](03-casos-de-uso/CU-05-seguir-estado-del-servicio.md) | Seguir estado del servicio | Cliente, Prestador de Servicio |
| [CU-06](03-casos-de-uso/CU-06-calificar-servicio-recibido.md) | Calificar servicio recibido | Cliente |
| [CU-07](03-casos-de-uso/CU-07-consultar-comisiones.md) | Consultar comisiones | Administrador de la Plataforma |
| [CU-08](03-casos-de-uso/CU-08-registrar-cuenta-de-cliente.md) | Registrar cuenta de cliente | Cliente |
| [CU-09](03-casos-de-uso/CU-09-iniciar-sesion.md) | Iniciar sesión | Cliente, Prestador de Servicio, Administrador de la Plataforma |
| [CU-10](03-casos-de-uso/CU-10-verificar-prestador.md) | Verificar prestador | Administrador de la Plataforma |
| [CU-11](03-casos-de-uso/CU-11-mantener-categorias-de-servicio.md) | Mantener categorías de servicio | Administrador de la Plataforma |
| [CU-12](03-casos-de-uso/CU-12-consultar-historial-de-servicios.md) | Consultar historial de servicios | Cliente, Prestador de Servicio |
| [CU-13](03-casos-de-uso/CU-13-consultar-comprobante-del-servicio.md) | Consultar comprobante del servicio | Cliente, Prestador de Servicio |
| [CU-14](03-casos-de-uso/CU-14-editar-disponibilidad.md) | Editar disponibilidad | Prestador de Servicio |
| [CU-15](03-casos-de-uso/CU-15-cancelar-servicio.md) | Cancelar servicio | Cliente, Prestador de Servicio |
| [CU-16](03-casos-de-uso/CU-16-pagar-servicio.md) | Pagar servicio | Cliente |
| [CU-17](03-casos-de-uso/CU-17-liquidar-ganancias-al-prestador.md) | Liquidar ganancias al prestador | Tiempo |

Los prototipos de cada caso de uso están en
[03-casos-de-uso/prototipos/](03-casos-de-uso/prototipos/) y se muestran dentro
de su documento.

## 04. Pruebas

| Caso de uso | Escenarios |
|-------------|------------|
| CU-01 | [CU-01-publicar-solicitud-de-servicio.feature](04-pruebas/CU-01-publicar-solicitud-de-servicio.feature) |
| CU-02 | [CU-02-registrar-perfil-de-prestador.feature](04-pruebas/CU-02-registrar-perfil-de-prestador.feature) |
| CU-03 | [CU-03-responder-a-solicitud-disponible.feature](04-pruebas/CU-03-responder-a-solicitud-disponible.feature) |
| CU-04 | [CU-04-contratar-prestador.feature](04-pruebas/CU-04-contratar-prestador.feature) |
| CU-05 | [CU-05-seguir-estado-del-servicio.feature](04-pruebas/CU-05-seguir-estado-del-servicio.feature) |
| CU-06 | [CU-06-calificar-servicio-recibido.feature](04-pruebas/CU-06-calificar-servicio-recibido.feature) |
| CU-07 | [CU-07-consultar-comisiones.feature](04-pruebas/CU-07-consultar-comisiones.feature) |
| CU-08 | [CU-08-registrar-cuenta-de-cliente.feature](04-pruebas/CU-08-registrar-cuenta-de-cliente.feature) |
| CU-09 | [CU-09-iniciar-sesion.feature](04-pruebas/CU-09-iniciar-sesion.feature) |
| CU-10 | [CU-10-verificar-prestador.feature](04-pruebas/CU-10-verificar-prestador.feature) |
| CU-11 | [CU-11-mantener-categorias-de-servicio.feature](04-pruebas/CU-11-mantener-categorias-de-servicio.feature) |
| CU-12 | [CU-12-consultar-historial-de-servicios.feature](04-pruebas/CU-12-consultar-historial-de-servicios.feature) |
| CU-13 | [CU-13-consultar-comprobante-del-servicio.feature](04-pruebas/CU-13-consultar-comprobante-del-servicio.feature) |
| CU-14 | [CU-14-editar-disponibilidad.feature](04-pruebas/CU-14-editar-disponibilidad.feature) |
| CU-15 | [CU-15-cancelar-servicio.feature](04-pruebas/CU-15-cancelar-servicio.feature) |
| CU-16 | [CU-16-pagar-servicio.feature](04-pruebas/CU-16-pagar-servicio.feature) |
| CU-17 | [CU-17-liquidar-ganancias-al-prestador.feature](04-pruebas/CU-17-liquidar-ganancias-al-prestador.feature) |

## 05. Diseño

- [Arquitectura: objetivos de diseño, estilo, componentes lógicos, vista física y realización del CU-01](05-diseno/arquitectura.md)
- [Lineamientos del backend](05-diseno/lineamientos-backend.md)
- [Lineamientos del frontend](05-diseno/lineamientos-frontend.md)
- [Lineamientos de la base de datos](05-diseno/lineamientos-base-de-datos.md)

## 06. Configuración

- [Ambiente de desarrollo](06-configuracion/ambiente-de-desarrollo.md)

## 07. Construcción

- [Estado de implementación](07-construccion/estado-de-implementacion.md)
- [Brechas de requerimientos](07-construccion/brechas-de-requerimientos.md)
- [Decisiones de diseño](07-construccion/decisiones-de-diseno.md)

## 08. Resultados de pruebas

- [Resultados de la ejecución de los escenarios](08-resultados-de-pruebas/resultados-pruebas.md)

## 09. Uso de IA

- [Herramientas, configuración y usos de IA](09-uso-de-ia/uso-de-ia.md)
