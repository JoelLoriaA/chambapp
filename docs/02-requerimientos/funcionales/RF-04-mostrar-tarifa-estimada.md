[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-04 — Mostrar tarifa estimada

## Descripción

El sistema debe mostrar al Cliente el rango de tarifa estimada de la categoría que eligió, formado por la tarifa mínima y la tarifa máxima de esa categoría, antes de que confirme la publicación de la solicitud. El mismo rango se muestra al Prestador de Servicio cuando revisa la solicitud.

## Actores

Cliente (primario); Prestador de Servicio (secundario).

## Necesidad

Resuelve el Problema 2 (Confiabilidad operativa y transparencia de tarifa). El cliente hoy no cuenta con ningún precio de referencia antes de negociar.

## Proceso Actual

Las actividades "Calcular tarifa verbal empírica", "Estimar tarifa empíricamente" y "Dar cotización de reparación" muestran que el precio se fija de forma verbal y empírica por el prestador, sin ningún parámetro de referencia disponible para el cliente.

## Solución Propuesta

Una referencia de precio por categoría, tomada de las categorías de servicio que mantiene el Administrador de la Plataforma (RF-12), mostrada al Cliente antes de confirmar la solicitud y al Prestador de Servicio antes de proponer su tarifa. El Prestador de Servicio propone su tarifa conociendo la zona del trabajo, con el traslado incluido, y el Cliente compara cada propuesta contra el rango.

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_fletes.bpmn](../../01-inicio/bpmn/proceso_fletes.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-01: Publicar solicitud de servicio
- CU-03: Responder a solicitud disponible

## Criterios de Aceptación

- El rango de tarifa estimada se muestra en menos de 3 segundos después de que el Cliente elige la categoría.
- El rango mostrado coincide con la tarifa mínima y la tarifa máxima vigentes de la categoría.
- El Prestador de Servicio ve el mismo rango que vio el Cliente al revisar la solicitud.
- Cuando el Cliente revisa las respuestas a su solicitud, el sistema muestra el rango de tarifa estimada junto a la tarifa propuesta por cada prestador.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 2.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
