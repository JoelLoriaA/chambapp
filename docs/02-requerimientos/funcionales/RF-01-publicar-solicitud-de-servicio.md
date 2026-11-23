[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-01 — Publicar solicitud de servicio

## Descripción

El sistema debe permitir al Cliente con sesión iniciada publicar una solicitud de servicio indicando la categoría, elegida entre las categorías de servicio activas, la ubicación del trabajo, una descripción del problema o la carga a transportar, y el método de pago.

## Actores

Cliente (primario).

## Necesidad

Resuelve el Problema 1 (Descubrimiento y confianza) de la Descripción del Problema. El cliente no cuenta hoy con ningún canal centralizado para exponer su necesidad al mercado de prestadores disponibles.

## Proceso Actual

En los tres procesos modelados, el cliente detecta la necesidad en los eventos de inicio "Rebalse u olor detectado", "Necesidad de transporte" y "Fuga o avería urgente", y de inmediato debe iniciar una búsqueda informal ("Buscar números de contactos previos", "Buscar número en WhatsApp o redes") o pedir recomendación a conocidos, sin ningún medio para registrar su solicitud de forma visible al mercado de prestadores.

## Solución Propuesta

Una publicación de solicitud que capture categoría, ubicación y descripción, la asocie a la cuenta del Cliente (RF-09) y la registre con estado "Pendiente". La solicitud tiene tres estados: "Pendiente" (publicada y sin prestador contratado), "Cancelada" (el Cliente la retiró antes de contratar) y "Contratada" (el Cliente contrató a un prestador, RF-05). Las categorías que se ofrecen son las que mantiene el Administrador de la Plataforma (RF-12).

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_fletes.bpmn](../../01-inicio/bpmn/proceso_fletes.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-01: Publicar solicitud de servicio

## Criterios de Aceptación

- El sistema no permite publicar una solicitud a una persona sin sesión iniciada como Cliente.
- El sistema no permite confirmar la solicitud si la categoría, la ubicación o la descripción no están definidas.
- La ubicación se elige del catálogo de provincias y cantones y lleva un detalle de la dirección obligatorio de máximo 200 caracteres.
- La descripción es obligatoria y tiene un máximo de 500 caracteres; una descripción de solo espacios cuenta como faltante.
- La solicitud publicada queda asociada a la cuenta del Cliente que la publicó.
- El sistema no permite confirmar la solicitud sin un método de pago elegido: una tarjeta registrada o efectivo (RF-16).
- La solicitud queda visible para los prestadores en un plazo no mayor a 30 segundos después de confirmarse.
- El Cliente puede cancelar una solicitud solo mientras está "Pendiente"; una solicitud "Cancelada" o "Contratada" deja de estar visible para los prestadores.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 1.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
