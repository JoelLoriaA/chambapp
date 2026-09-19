[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-08 — Calcular comisión y generar comprobante

## Descripción

El sistema debe calcular automáticamente la comisión de la plataforma por cada servicio en estado "Completado" y generar un comprobante de transacción accesible para el Cliente, el Prestador y el Administrador.

## Actores

Administrador de la Plataforma (primario); Cliente (secundario); Prestador de Servicio (secundario).

## Necesidad

Resuelve el Problema 2 (Confiabilidad operativa y transparencia de tarifa). El pago hoy se realiza en efectivo, sin ningún registro que permita a la plataforma cobrar por la intermediación ni al cliente comprobar lo pagado.

## Proceso Actual

Las actividades "Pagar en efectivo o SINPE Móvil", "Pagar tarifa al fletero" y "Pagar en efectivo al terminar" muestran que el pago ocurre sin ningún comprobante, confirmado por "Recibir pago sin entregar comprobante" y "Recibir pago sin entregar garantía".

## Solución Propuesta

Un módulo que calcule la comisión sobre la tarifa final acordada y emita un comprobante digital descargable.

## Documentos de Referencia

- proceso_septico.bpmn
- proceso_fletes.bpmn
- proceso_emergencias.bpmn

## Casos de Uso Relacionados

- CU-07: Consultar comisiones y comprobantes

## Criterios de Aceptación

- El comprobante se genera en menos de 5 segundos después de que el estado cambie a "Completado".
- El comprobante incluye categoría de servicio, tarifa final, comisión cobrada y fecha.

## Referencias

Documento de Descripción del Problema (Fase 0), Problema 2.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
