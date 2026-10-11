[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-15 — Responder a solicitud de servicio

## Descripción

El sistema debe permitir al Prestador de Servicio con perfil en estado "Activo" responder a una solicitud en estado "Pendiente" que coincida con su categoría y su zona de cobertura, indicando la tarifa que propone.

## Actores

Prestador de Servicio (primario); Cliente (secundario, recibe la respuesta).

## Necesidad

Resuelve el Problema 1 (Descubrimiento y confianza) y el Problema 2 (Confiabilidad operativa y transparencia de tarifa). El cliente hoy recibe una sola cotización, la del prestador que logró contactar, y no tiene con qué compararla. Para que pueda elegir, varios prestadores deben poder ofrecer su tarifa sobre la misma solicitud, y esa tarifa no puede ser arbitraria.

## Proceso Actual

La cotización la da un solo prestador, de forma verbal y sin referencia ("Explicar problema y pedir cotización", "Calcular tarifa verbal empírica", "Enviar cotización verbal", "Dar cotización de reparación"). El cliente la acepta o vuelve a empezar la búsqueda, y de lo cotizado no queda registro.

## Solución Propuesta

Una respuesta del Prestador de Servicio que registre su tarifa propuesta para la solicitud y la deje disponible para el Cliente junto a las respuestas de los demás prestadores. La tarifa propuesta incluye el traslado y debe estar dentro del rango de tarifa estimada de la categoría (RF-04).

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_fletes.bpmn](../../01-inicio/bpmn/proceso_fletes.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-03: Responder a solicitud disponible

## Criterios de Aceptación

- El sistema no registra la respuesta si el Prestador de Servicio no indica la tarifa que propone.
- El sistema no registra una tarifa propuesta menor que la tarifa mínima ni mayor que la tarifa máxima de la categoría de la solicitud.
- El sistema no permite responder a una solicitud que ya no está en estado "Pendiente".
- El sistema no permite que un mismo Prestador de Servicio registre más de una respuesta para la misma solicitud.
- La respuesta registrada queda disponible para el Cliente que publicó la solicitud, con el nombre del Prestador de Servicio y su tarifa propuesta.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 1 y Problema 2.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-10-11
