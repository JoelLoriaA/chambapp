[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-01 — Publicar solicitud de servicio

## Descripción

El sistema debe permitir al Cliente publicar una solicitud de servicio indicando la categoría (limpieza de tanque séptico, flete, o reparación de urgencia), la ubicación del trabajo y una descripción del problema o la carga a transportar.

## Actores

Cliente (primario).

## Necesidad

Resuelve el Problema 1 (Descubrimiento y confianza) de la Descripción del Problema. El cliente no cuenta hoy con ningún canal centralizado para exponer su necesidad al mercado de prestadores disponibles.

## Proceso Actual

En los tres procesos modelados, el cliente detecta la necesidad en los eventos de inicio "Rebalse u olor detectado", "Necesidad de transporte" y "Fuga o avería urgente", y de inmediato debe iniciar una búsqueda informal ("Buscar números de contactos previos", "Buscar número en WhatsApp o redes") o pedir recomendación a conocidos, sin ningún medio para registrar su solicitud de forma visible al mercado de prestadores.

## Solución Propuesta

Un formulario de solicitud en la aplicación que capture categoría, ubicación y descripción, y la registre en la base de solicitudes activas del sistema con estado "Pendiente".

## Documentos de Referencia

- proceso_septico.bpmn
- proceso_fletes.bpmn
- proceso_emergencias.bpmn

## Casos de Uso Relacionados

- CU-01: Publicar solicitud de servicio

## Criterios de Aceptación

- El sistema no permite confirmar la solicitud si la categoría o la ubicación no están definidas.
- La solicitud queda visible para los prestadores en un plazo no mayor a 30 segundos después de confirmarse.

## Referencias

Documento de Descripción del Problema (Fase 0), Problema 1.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
