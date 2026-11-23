# Checklist de calidad de la especificación: CU-10 — Revisar y verificar perfiles de prestador

**Propósito**: Validar la especificación antes de planificar
**Creada**: 2026-11-22
**Funcionalidad**: [spec.md](../spec.md)

## Calidad del contenido

- [x] Sin detalles de implementación (lenguajes, frameworks, APIs, tablas): la spec habla de pantallas, datos y reglas; el esquema y los nombres de tablas viven en los documentos citados y en el futuro `data-model.md`
- [x] Centrada en el valor para el usuario y el negocio (la promesa de prestadores verificados del RF-11)
- [x] Redactada para personas no técnicas
- [x] Todas las secciones obligatorias completas (escenarios, casos límite, requisitos, entidades, criterios de éxito, supuestos)

## Completitud de requisitos

- [x] No quedan marcadores [NEEDS CLARIFICATION]: las dos ambigüedades reales se resuelven como brechas con decisión "Diferida" (fotografías, brecha 12; notificaciones, brecha 14) y el resto tiene un valor por defecto razonable documentado en Supuestos
- [x] Los requisitos son comprobables y sin ambigüedad (estado final, mensaje de error, orden de la lista, límite del motivo)
- [x] Los criterios de éxito son medibles (tiempos, porcentajes, pruebas de acceso)
- [x] Los criterios de éxito no dependen de la tecnología
- [x] Todos los escenarios de aceptación están definidos y mapeados a las historias de usuario
- [x] Los casos límite están identificados (concurrencia, perfil ya decidido, motivo límite, acceso por rol, datos no expuestos)
- [x] El alcance está delimitado (Incluye / No incluye explícitos)
- [x] Dependencias y supuestos identificados (CU-02 y CU-08 integrados, sin fotografías, sin notificaciones)

## Preparación de la funcionalidad

- [x] Todos los requisitos funcionales tienen criterios de aceptación claros
- [x] Los escenarios de usuario cubren los flujos principal y alternativos del `.feature` (FA-01 a FA-04 y la prueba de acceso del Cliente)
- [x] La funcionalidad cumple los resultados medibles de los criterios de éxito
- [x] No se filtran detalles de implementación en la especificación

## Notas

- La `spec.md` anterior de esta rama (`feature/CU-10-verify-provider`) se descarta; los nombres de carpetas de `specs/` son identificadores y no se renombran por la rama.
- Antes de `/speckit-plan` hay que registrar en `docs/07-construccion/brechas-de-requerimientos.md` las brechas 12 (fotografías, decisión Diferida) y 14 (notificaciones, decisión Diferida), crear sus issues con la etiqueta `brecha` y agregar la nota de cobertura provisional al `.feature` del CU-10, como pide el principio I de la constitución. Esta spec ya cita esas brechas como si existieran para que el plan no las invente.
- Notas de diseño ya confirmadas contra la fuente del CU-02 (no son `[NEEDS CLARIFICATION]`):
  - `provider_profiles.status` es `VARCHAR(30)` con `CHECK` sobre `PENDING_VERIFICATION`, `ACTIVE` y `REJECTED`; las dos decisiones no tocan ese `CHECK`.
  - `provider_profiles.rejection_reason` es `VARCHAR(500) NULL`, así que el límite de FR-008 tiene respaldo en la base y el motivo de un perfil aprobado queda nulo.
  - `identification_number` es `VARCHAR(9)` con un `CHECK` de 9 dígitos; por eso FR-018 exige mostrarlo con el formato legible sin cambiar el dato guardado.
  - `user_accounts.full_name`, `email` y `phone` vienen del CU-08; la lista y el detalle solo los leen.
  - No existe columna de auditoría de la decisión: la fecha, la hora y el Administrador se agregan en el cambio de esquema del CU-10 (FR-014), previsto en el `data-model.md` del plan.
- El estado final de un perfil aprobado o rechazado lo vuelve a calcular el CU-02 y el CU-09 FA-04 con la misma columna `status`, así que el CU-10 no necesita avisar al prestador por otro canal (FR-015, brecha 14).
