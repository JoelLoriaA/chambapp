[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-14 — Calcular comisión de la plataforma

## Descripción

El sistema debe calcular la comisión de la plataforma de cada servicio que pase a estado "Completado", aplicando a la tarifa final el porcentaje de comisión de su categoría, y registrarla como retenida cuando el pago fue con tarjeta, o como saldo pendiente del Prestador de Servicio cuando el pago fue en efectivo.

## Actores

Administrador de la Plataforma (primario); Prestador de Servicio (secundario).

## Necesidad

Resuelve el Problema 4 (Sostenibilidad de la intermediación). La plataforma conecta al cliente con el prestador, y esa intermediación solo se sostiene si la plataforma recibe una parte de cada servicio que consigue. La comisión se le descuenta al Prestador de Servicio, que solo paga cuando gana, y el Cliente paga un solo monto.

## Proceso Actual

Hoy el prestador consigue clientes solo por contactos previos o recomendaciones ("Buscar números de contactos previos", "Buscar recomendado por cuenta propia", "Buscar número en WhatsApp o redes"). No existe un intermediario que le traiga trabajo, porque nadie tiene cómo sostener ese papel.

## Solución Propuesta

Un cálculo automático de la comisión al completarse cada servicio, con el porcentaje que el Administrador de la Plataforma define por categoría (RF-12). Cuando el servicio se pagó con tarjeta, la comisión se retiene del monto cobrado. Cuando se pagó en efectivo, el prestador recibió todo el dinero, y la comisión se suma a su saldo pendiente, que se descuenta en su liquidación semanal (RF-17). El Administrador de la Plataforma consulta las comisiones calculadas.

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_fletes.bpmn](../../01-inicio/bpmn/proceso_fletes.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-07: Consultar comisiones

## Criterios de Aceptación

- La comisión es igual a la tarifa final multiplicada por el porcentaje de comisión que tenía la categoría cuando se publicó la solicitud.
- Cuando el pago fue con tarjeta, la comisión queda registrada como retenida.
- Cuando el pago fue en efectivo, la comisión se suma al saldo pendiente del Prestador de Servicio.
- Un servicio cancelado no genera comisión.
- El Administrador de la Plataforma puede consultar las comisiones de un rango de fechas, filtradas por categoría, con su total.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 4.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-10-13
