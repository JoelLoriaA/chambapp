[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-05 — Contratar prestador

## Descripción

El sistema debe permitir al Cliente comparar a los prestadores que respondieron a su solicitud, con el nombre, la fotografía de perfil, la calificación promedio y la tarifa propuesta de cada uno, y contratar directamente a uno de ellos, sin necesidad de un tercero que gestione la contratación.

## Actores

Cliente (primario); Prestador de Servicio (secundario).

## Necesidad

Resuelve el Problema 3 (Dependencia de un intermediario sin comunicación directa). El cliente hoy depende de que un tercero ajeno al servicio (por ejemplo, un arrendador) gestione el contacto con el prestador.

## Proceso Actual

Las actividades "Notificar avería al arrendador", "Esperar respuesta del arrendador" y la compuerta "¿Arrendador gestiona pronto?" muestran que el cliente no puede contactar directamente al prestador: depende de que un intermediario decida cuándo y cómo actuar.

## Solución Propuesta

Una comparación de los prestadores que respondieron a la solicitud, a partir de la cual el Cliente contrata directamente al que elija, sin ningún intermediario en el proceso. La fotografía de perfil del prestador contratado permite al Cliente reconocer a la persona que llega a prestar el servicio.

## Documentos de Referencia

- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-04: Contratar prestador

## Criterios de Aceptación

- El sistema muestra, por cada prestador que respondió a la solicitud, su nombre, su fotografía de perfil, su calificación promedio y su tarifa propuesta.
- Al contratar, la tarifa final del servicio es la tarifa propuesta por el prestador elegido.
- El sistema impide que el Cliente contrate a más de un prestador para la misma solicitud.
- Al contratar, el servicio pasa a estado "Confirmado", el sistema notifica al prestador contratado y descarta las respuestas de los demás prestadores.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 3 y su caso concreto.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
