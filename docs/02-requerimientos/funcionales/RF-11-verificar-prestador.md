[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-11 — Verificar prestador

## Descripción

El sistema debe permitir al Administrador de la Plataforma revisar el nombre completo, el número de identificación, la fotografía del documento de identidad y la fotografía de perfil de un Prestador de Servicio cuyo perfil está pendiente de verificación, y aprobar o rechazar ese perfil.

## Actores

Administrador de la Plataforma (primario); Prestador de Servicio (secundario, recibe el resultado).

## Necesidad

Resuelve el Problema 1 (Descubrimiento y confianza). El cliente hoy no tiene cómo saber quién es la persona que va a entrar a su casa. La visión del sistema ofrece prestadores verificados, y esa promesa solo se sostiene si alguien comprueba la identidad del prestador antes de que reciba solicitudes.

## Proceso Actual

El cliente contrata a quien tiene guardado o a quien le recomiendan ("Buscar números de contactos previos", "Buscar recomendado por cuenta propia", "Buscar fontanero barato en contactos"). En ningún punto de los tres procesos alguien comprueba la identidad del prestador.

## Solución Propuesta

Una revisión a cargo del Administrador de la Plataforma, que consulta los perfiles pendientes de verificación, compara el nombre y el número de identificación indicados con los que aparecen en la fotografía del documento, compara la fotografía de perfil con la del documento, y registra su decisión. El perfil aprobado queda activo y el rechazado no recibe solicitudes.

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-10: Verificar prestador

## Criterios de Aceptación

- El sistema muestra al Administrador de la Plataforma, para cada perfil pendiente de verificación, el nombre completo, el número de identificación, la fotografía del documento de identidad y la fotografía de perfil.
- El sistema solo permite aprobar o rechazar perfiles en estado "Pendiente de verificación".
- Al aprobar, el perfil pasa a estado "Activo".
- Al rechazar, el sistema exige al Administrador de la Plataforma indicar el motivo, y el perfil pasa a estado "Rechazado".
- El sistema notifica al Prestador de Servicio el resultado de la verificación, con el motivo cuando es un rechazo.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 1 y visión del sistema.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-10-11
