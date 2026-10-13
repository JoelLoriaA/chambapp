[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-08 — Generar comprobante del servicio

## Descripción

El sistema debe generar un comprobante de cada servicio que pase a estado "Completado", que puedan consultar el Cliente y el Prestador de Servicio que participaron en él.

## Actores

Cliente (primario); Prestador de Servicio (primario).

## Necesidad

Resuelve el Problema 2 (Confiabilidad operativa y transparencia de tarifa), en lo que se refiere a la nula trazabilidad o comprobante del servicio prestado. Sin un comprobante, ninguna de las dos partes puede demostrar qué se pagó, cuánto ni por cuál servicio.

## Proceso Actual

Los tres procesos terminan con un pago del que no queda constancia ("Pagar en efectivo o SINPE Móvil", "Pagar tarifa al fletero", "Pagar en efectivo al terminar", "Recibir pago sin entregar comprobante", "Recibir pago sin entregar garantía").

## Solución Propuesta

Un comprobante que el sistema genera al completarse el servicio. El Cliente ve el monto total que pagó. El Prestador de Servicio ve además el desglose entre la tarifa final, la comisión de la plataforma (RF-14) y lo que le corresponde.

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_fletes.bpmn](../../01-inicio/bpmn/proceso_fletes.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-13: Consultar comprobante del servicio

## Criterios de Aceptación

- El comprobante se genera en menos de 5 segundos después de que el servicio cambie a estado "Completado".
- El comprobante que ve el Cliente incluye la categoría, la fecha, el nombre del Prestador de Servicio, la tarifa final y el método de pago, con la marca y los últimos cuatro dígitos de la tarjeta cuando el pago fue con tarjeta.
- El comprobante que ve el Prestador de Servicio incluye los mismos datos, más el porcentaje y el monto de la comisión, y el monto que le corresponde.
- Solo el Cliente y el Prestador de Servicio que participaron en el servicio pueden consultar su comprobante.
- Un servicio cancelado no genera comprobante.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 2.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-10-13
