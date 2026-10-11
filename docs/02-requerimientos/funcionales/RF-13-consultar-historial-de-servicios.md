[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-13 — Consultar historial de servicios

## Descripción

El sistema debe permitir al Cliente y al Prestador de Servicio consultar la lista de los servicios en los que participaron, con la categoría, la fecha, el estado, la tarifa final y el nombre de la otra parte de cada uno.

## Actores

Cliente (primario); Prestador de Servicio (primario).

## Necesidad

Resuelve el Problema 2 (Confiabilidad operativa y transparencia de tarifa), en lo que se refiere a la nula trazabilidad del servicio prestado. Sin un historial, ni el Cliente ni el Prestador de Servicio pueden volver sobre un servicio pasado para comprobar qué se acordó, cuándo se hizo o si se canceló.

## Proceso Actual

Los tres procesos terminan con un pago del que no queda constancia ("Pagar en efectivo o SINPE Móvil", "Pagar tarifa al fletero", "Pagar en efectivo al terminar", "Recibir pago sin entregar comprobante", "Recibir pago sin entregar garantía"). Una vez terminado el servicio, ninguna de las dos partes conserva un registro de lo ocurrido.

## Solución Propuesta

Una consulta que reúna, para la persona con sesión iniciada, los servicios en los que participó, incluidos los completados y los cancelados.

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_fletes.bpmn](../../01-inicio/bpmn/proceso_fletes.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-12: Consultar historial de servicios

## Criterios de Aceptación

- El historial de una persona muestra únicamente los servicios en los que participó como Cliente o como Prestador de Servicio.
- El historial incluye los servicios en estado "Completado" y "Cancelado", cada uno con su fecha.
- Los servicios se muestran ordenados del más reciente al más antiguo.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 2.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-10-11
