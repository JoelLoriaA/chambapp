[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-06 — Registrar y mostrar estado del servicio

## Descripción

El sistema debe registrar cada cambio del estado del servicio (Confirmado, En camino, En ejecución, Completado o Cancelado) en el momento en que ocurre, y mostrarlo al Cliente y al Prestador de Servicio en la lista de la aplicación en un plazo no mayor a 10 segundos después del cambio. Las listas se actualizan solas cada 5 segundos; el intervalo es un parámetro de configuración del sistema y nunca debe superar el plazo de 10 segundos.

## Actores

Cliente (primario); Prestador de Servicio (primario).

## Necesidad

Resuelve el Problema 2 (Confiabilidad operativa y transparencia de tarifa). El cliente hoy no tiene ninguna visibilidad sobre si el servicio se va a concretar hasta que ya sea demasiado tarde para buscar otra opción.

## Proceso Actual

Las compuertas "¿Responde llamada?", "¿Acepta precio y fecha?", "¿Llegan a acuerdo?", "¿Fletero llega a tiempo?" y "¿Consigue técnico disponible?" muestran que el proceso puede desviarse hacia un desenlace fallido en cualquier punto, sin que el cliente reciba ninguna alerta previa ni sepa en qué momento debe abandonar la espera.

## Solución Propuesta

Un registro del estado del servicio, visible para ambas partes, que el Prestador de Servicio actualiza en cada etapa y que notifica al Cliente ante cada cambio. Cualquiera de las dos partes puede cancelar el servicio antes de que esté completado.

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_fletes.bpmn](../../01-inicio/bpmn/proceso_fletes.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-05: Seguir estado del servicio
- CU-15: Cancelar servicio

## Criterios de Aceptación

- Toda cancelación, sin importar quién la origine, queda registrada con marca de tiempo.
- El cliente recibe una notificación ante cada cambio de estado.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 2.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
