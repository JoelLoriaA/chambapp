# Checklist de calidad de la especificación: CU-05 — Seguir estado del servicio

**Propósito**: Validar que la especificación esté completa y cerrada antes de la implementación
**Creada**: 2026-11-21 | **Revisada**: 2026-11-21 (alineada con CU-04)
**Funcionalidad**: [spec.md](../spec.md)

## Calidad del contenido

- [x] Sin detalles de implementación prematuros (lenguajes, frameworks, APIs en spec.md)
- [x] Centrada en el valor para el usuario y el negocio (Problema 2: Visibilidad operativa y certeza)
- [x] Redactada para personas no técnicas
- [x] Todas las secciones obligatorias completas

## Completitud de requisitos

- [x] No quedan marcadores [NEEDS CLARIFICATION] — las 5 preguntas abiertas del análisis fueron resueltas por el equipo:
  - PREGUNTA-01: Notificación visual in-app sin tabla de BD ni push/email.
  - PREGUNTA-02: Publicación de `ServiceCompletedEvent`; comisión y comprobante por listeners (stubs que solo registran en bitácora). Lo que verificarían está diferido con las etiquetas del `.feature`: comisión `@diferido-CU-16 @diferido-RF-14`, comprobante `@diferido-CU-13`, cobro con tarjeta `@diferido-CU-16`.
  - PREGUNTA-03: Sin tablas físicas de comisiones ni comprobantes en este CU (se crean en issues #23 y #26).
  - PREGUNTA-04: La pantalla de seguimiento muestra los datos de contacto que CU-04 libera hoy (correo y, para el prestador, ubicación exacta); nombre y teléfono llegan con los perfiles CU-02 / CU-08.
  - PREGUNTA-05: Se incluye botón "Cancelar servicio" navegando a placeholder `/cancel-service/:id` ("Funcionalidad en desarrollo (CU-15)").
- [x] Los requisitos son comprobables y sin ambigüedad
- [x] Los criterios de éxito son medibles (RF-06: plazo no mayor a 10 segundos; listas refrescadas cada 5 segundos)
- [x] Todos los escenarios de aceptación están definidos (escenarios del `.feature` sin tarjeta + historia de usuario 5); los escenarios con tarjeta, comisión y comprobante están marcados como diferidos (`@diferido-CU-16`, `@diferido-RF-14`, `@diferido-CU-13`)
- [x] Los casos límite están identificados (FA-01 fuera de secuencia, servicio ya completado o cancelado)
- [x] El alcance está delimitado
- [x] Dependencias y supuestos identificados (CU-04 ya en la rama; solo falta su frontend, `B-CU04-FE`)

## Reutilización de CU-04 e historial

- [x] La tabla `services`, `ServiceEntity`, `ServiceRepository`, `ServiceStatus` y los datos demo `014-04` se reutilizan; no se crea otra tabla `services` ni un servicio demo
- [x] `ck_services_status` se amplía en un changeset propio (`015-01`) sin editar `014-02`
- [x] `service_status_history` (fila 19 del #49) guarda estado anterior, estado nuevo, autor (`changed_by`, FK a `user_accounts`) y hora; el `CONFIRMED` inicial se lee de `services.created_at`
- [x] Los códigos de error 4010–4013 no chocan con los de CU-01 (4001–4006) ni CU-04 (5001–5003)

## Preparación de la funcionalidad

- [x] Todos los requisitos funcionales tienen criterios de aceptación claros
- [x] Los escenarios de usuario cubren los flujos principales y alternativos
- [x] La funcionalidad cumple los resultados medibles de los criterios de éxito
- [x] Plan técnico, modelo de datos y tareas generados y alineados con la constitución

## Notas

- Todos los ítems pasan. La especificación está aprobada y cerrada para implementación.
- Sigue pendiente de otro issue: `final_fee` nulo en servicios cancelados (fila 9 del #49).
