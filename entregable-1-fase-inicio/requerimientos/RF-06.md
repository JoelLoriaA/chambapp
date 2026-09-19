[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-06 — Registrar y mostrar estado del servicio

## Descripción

El sistema debe registrar y mostrar, en un plazo no mayor a 5 segundos después de cada cambio, tanto al Cliente como al Prestador, el estado del servicio: Confirmado, En camino, En ejecución, Completado o Cancelado.

## Actores

Cliente (primario); Prestador de Servicio (primario).

## Necesidad

Resuelve el Problema 2 (Confiabilidad operativa y transparencia de tarifa). El cliente hoy no tiene ninguna visibilidad sobre si el servicio se va a concretar hasta que ya sea demasiado tarde para buscar otra opción.

## Proceso Actual

Las compuertas "¿Responde llamada?", "¿Acepta precio y fecha?", "¿Llegan a acuerdo?", "¿Fletero llega a tiempo?" y "¿Consigue técnico disponible?" muestran que el proceso puede desviarse hacia un desenlace fallido en cualquier punto, sin que el cliente reciba ninguna alerta previa ni sepa en qué momento debe abandonar la espera.

## Solución Propuesta

Una máquina de estados visible para ambas partes, actualizada por el prestador en cada etapa del servicio, con notificación automática ante cada cambio.

## Documentos de Referencia

- proceso_septico.bpmn
- proceso_fletes.bpmn
- proceso_emergencias.bpmn

## Casos de Uso Relacionados

- CU-05: Seguir estado del servicio

## Criterios de Aceptación

- Toda cancelación, sin importar quién la origine, queda registrada con marca de tiempo.
- El cliente recibe una notificación ante cada cambio de estado.

## Referencias

Documento de Descripción del Problema (Fase 0), Problema 2.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
