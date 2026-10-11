[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-07 — Calificar al prestador

## Descripción

El sistema debe permitir al Cliente calificar al Prestador de Servicio con una puntuación de 1 a 5 y un comentario opcional, una vez que el servicio esté en estado "Completado".

## Actores

Cliente (primario).

## Necesidad

Resuelve el Problema 1 (Descubrimiento y confianza). No existe hoy ningún mecanismo para que un cliente futuro conozca la experiencia de otros clientes con el mismo prestador.

## Proceso Actual

Las actividades "Recibir pago sin entregar comprobante" y "Recibir pago sin entregar garantía" muestran que el proceso termina sin dejar ningún registro de la calidad del servicio prestado.

## Solución Propuesta

Una calificación posterior al servicio, cuyo promedio se refleja en el perfil del Prestador de Servicio y es el que ven los clientes al comparar prestadores (RF-05).

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-06: Calificar servicio recibido

## Criterios de Aceptación

- La opción de calificar solo está disponible cuando el estado del servicio es "Completado".
- El promedio de calificación del Prestador de Servicio queda actualizado en un plazo no mayor a 5 segundos después de registrarse cada calificación nueva.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 1.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
