[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-09 — Registrar cuenta de cliente

## Descripción

El sistema debe permitir que una persona cree una cuenta de Cliente indicando su nombre completo, su número de teléfono, su correo electrónico y una contraseña.

## Actores

Cliente (primario).

## Necesidad

Resuelve el Problema 1 (Descubrimiento y confianza). Para que una solicitud, una calificación o un comprobante pertenezcan a alguien, el sistema debe conocer al Cliente antes de que publique. Sin una cuenta, RF-01 no tiene de dónde tomar los datos de quien solicita el servicio, y el Prestador de Servicio no tiene forma de saber a quién va a atender.

## Proceso Actual

En los tres procesos el cliente no se identifica ante nadie. Lo único que el prestador conoce de él es el número desde el que llama o escribe ("Llamar por teléfono a prestador", "Enviar detalles de carga por mensaje"), y no queda ningún registro de quién solicitó el servicio.

## Solución Propuesta

Un registro de cuenta que capture nombre completo, teléfono, correo electrónico y contraseña, y deje la cuenta habilitada para iniciar sesión (RF-10).

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_fletes.bpmn](../../01-inicio/bpmn/proceso_fletes.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-08: Registrar cuenta de cliente

## Criterios de Aceptación

- El sistema no crea la cuenta si falta el nombre completo, el teléfono, el correo electrónico o la contraseña.
- El sistema no crea la cuenta si el correo electrónico o el teléfono ya pertenecen a otra cuenta.
- Al crear la cuenta, el sistema la registra con los cuatro datos indicados y confirma su creación al Cliente.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 1.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-10-11
