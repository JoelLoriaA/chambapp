[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-04 — Mostrar tarifa estimada

## Descripción

El sistema debe calcular y mostrar al Cliente un rango de tarifa estimada, basado en la categoría del servicio y la distancia, antes de que confirme la publicación de la solicitud.

## Actores

Cliente (primario).

## Necesidad

Resuelve el Problema 2 (Confiabilidad operativa y transparencia de tarifa). El cliente hoy no cuenta con ningún precio de referencia antes de negociar.

## Proceso Actual

Las actividades "Calcular tarifa verbal empírica", "Estimar tarifa empíricamente" y "Dar cotización de reparación" muestran que el precio se fija de forma verbal y empírica por el prestador, sin ningún parámetro de referencia disponible para el cliente.

## Solución Propuesta

Un cálculo automático de tarifa estimada, basado en una tarifa base por categoría más un costo variable por distancia, mostrado antes de confirmar la solicitud.

## Documentos de Referencia

- proceso_septico.bpmn
- proceso_fletes.bpmn
- proceso_emergencias.bpmn

## Casos de Uso Relacionados

- CU-01: Publicar solicitud de servicio
- CU-03: Responder a solicitud disponible

## Criterios de Aceptación

- El rango de tarifa estimada se muestra en pantalla en menos de 3 segundos después de ingresar la ubicación.
- El rango mostrado no difiere en más de un 15% respecto a la tarifa final acordada, medido sobre una muestra de servicios completados.

## Referencias

Documento de Descripción del Problema (Fase 0), Problema 2.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
