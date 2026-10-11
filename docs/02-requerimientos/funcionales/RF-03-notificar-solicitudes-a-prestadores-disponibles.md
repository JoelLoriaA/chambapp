[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-03 — Notificar solicitudes a prestadores disponibles

## Descripción

El sistema debe notificar automáticamente a los prestadores con perfil activo cuya categoría y zona de cobertura coincidan con una nueva solicitud publicada.

## Actores

Prestador de Servicio (primario); Cliente (secundario, origina la solicitud que dispara la notificación).

## Necesidad

Resuelve el Problema 1 (Descubrimiento y confianza). El cliente hoy contacta únicamente al prestador que ya conoce, dejando fuera a los demás prestadores disponibles en la zona.

## Proceso Actual

Las actividades "Llamar por teléfono a prestador", "Enviar detalles de carga por mensaje" y "Buscar recomendado por cuenta propia" muestran que el contacto ocurre solo con un prestador a la vez, elegido por conocimiento previo, sin que el resto de prestadores disponibles se entere de la solicitud.

## Solución Propuesta

Un motor de notificaciones que compare categoría y ubicación de cada solicitud contra el perfil de los prestadores activos y les notifique en un plazo no mayor a 30 segundos.

## Documentos de Referencia

- proceso_septico.bpmn
- proceso_fletes.bpmn
- proceso_emergencias.bpmn

## Casos de Uso Relacionados

- CU-03: Responder a solicitud disponible

## Criterios de Aceptación

- La notificación llega a todos los prestadores activos que cumplan categoría y radio de cobertura en menos de 30 segundos tras la publicación.
- Un prestador fuera de la zona de cobertura de la solicitud no recibe la notificación.

## Referencias

Documento de Descripción del Problema (Fase 0), Problema 1.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
