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

Una notificación automática a los prestadores con perfil en estado "Activo" cuya categoría y zona de cobertura coincidan con las de la solicitud, enviada en un plazo no mayor a 30 segundos.

**Regla de coincidencia:** una solicitud llega a un prestador si su perfil está "Activo", la categoría de la solicitud está entre las categorías de su perfil y el cantón de la solicitud está entre los cantones de cobertura de su perfil. La regla se aplica al listar las solicitudes disponibles y también al abrir una, responderla o descartarla: si no se cumple, la solicitud no está disponible para ese prestador.

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_fletes.bpmn](../../01-inicio/bpmn/proceso_fletes.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-03: Responder a solicitud disponible

## Criterios de Aceptación

- La notificación llega a todos los prestadores con perfil en estado "Activo" que cumplan categoría y zona de cobertura en menos de 30 segundos tras la publicación.
- Un prestador con perfil en estado "Pendiente de verificación" o "Rechazado" no recibe la notificación.
- Un prestador fuera de la zona de cobertura de la solicitud no recibe la notificación.
- Un prestador cuyo saldo pendiente supera el límite definido por la plataforma no recibe notificaciones de solicitudes con pago en efectivo, hasta que su saldo baje de ese límite (RF-14).

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 1.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
