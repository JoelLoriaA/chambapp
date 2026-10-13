[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-16 — Pagar servicio

## Descripción

El sistema debe permitir al Cliente elegir, al publicar una solicitud, si pagará con una tarjeta registrada o en efectivo, y debe cobrar la tarifa final a la tarjeta cuando el servicio pase a estado "Completado".

## Actores

Cliente (primario); Procesador de pagos (secundario, sistema externo).

## Necesidad

Resuelve el Problema 2 (Confiabilidad operativa y transparencia de tarifa) y el Problema 4 (Sostenibilidad de la intermediación). El pago con tarjeta deja registro de lo cobrado, y permite que la plataforma retenga su comisión sin depender de que el prestador la pague por su cuenta.

## Proceso Actual

El pago se hace en efectivo o por transferencia directa entre las partes, sin que quede registro del monto ni del servicio al que corresponde ("Pagar en efectivo o SINPE Móvil", "Pagar tarifa al fletero", "Pagar en efectivo al terminar", "Recibir pago sin entregar comprobante").

## Solución Propuesta

El Cliente registra su tarjeta por medio del procesador de pagos, que es quien conserva sus datos completos (RS-03). Al publicar una solicitud con pago con tarjeta, el sistema solicita al procesador una reserva por la tarifa máxima de la categoría, que retiene el monto sin cobrarlo. Como la tarifa propuesta nunca supera ese máximo (RF-15), la reserva cubre siempre el cobro final. Al completarse el servicio, se cobra la tarifa final y se libera el resto de la reserva.

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_fletes.bpmn](../../01-inicio/bpmn/proceso_fletes.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-16: Pagar servicio

## Criterios de Aceptación

- El sistema no publica una solicitud con pago con tarjeta si el procesador de pagos rechaza la reserva, y permite al Cliente elegir otra tarjeta registrada o el pago en efectivo.
- La reserva es por la tarifa máxima de la categoría de la solicitud.
- Al pasar el servicio a estado "Completado", el sistema cobra la tarifa final y libera la diferencia entre la reserva y la tarifa final.
- Cuando el servicio se cancela, el sistema libera la reserva completa y no cobra nada.
- Cuando el Cliente eligió pagar en efectivo, el sistema no solicita ninguna reserva ni realiza ningún cobro.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 2 y Problema 4.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-10-13
