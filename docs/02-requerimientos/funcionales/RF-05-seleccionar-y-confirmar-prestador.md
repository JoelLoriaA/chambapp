[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-05 — Seleccionar y confirmar prestador

## Descripción

El sistema debe permitir al Cliente visualizar la lista de prestadores que respondieron a su solicitud y seleccionar directamente a uno para confirmar el servicio, sin necesidad de un tercero que gestione la contratación.

## Actores

Cliente (primario); Prestador de Servicio (secundario).

## Necesidad

Resuelve el Problema 3 (Dependencia de un intermediario sin comunicación directa). El cliente hoy depende de que un tercero ajeno al servicio (por ejemplo, un arrendador) gestione el contacto con el prestador.

## Proceso Actual

Las actividades "Notificar avería al arrendador", "Esperar respuesta del arrendador" y la compuerta "¿Arrendador gestiona pronto?" muestran que el cliente no puede contactar directamente al prestador: depende de que un intermediario decida cuándo y cómo actuar.

## Solución Propuesta

Una vista donde el Cliente compara a los prestadores postulados y confirma directamente al que elija, sin ningún intermediario en el proceso.

## Documentos de Referencia

- proceso_emergencias.bpmn

## Casos de Uso Relacionados

- CU-04: Seleccionar y confirmar prestador

## Criterios de Aceptación

- El sistema impide que el cliente confirme más de un prestador para la misma solicitud.
- Al confirmar, el sistema notifica al prestador seleccionado y descarta automáticamente a los demás postulantes.

## Referencias

Documento de Descripción del Problema (Fase 0), Problema 3; Historia 3 (Anexo A).

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
