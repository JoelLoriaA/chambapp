[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-12 — Mantener categorías de servicio

## Descripción

El sistema debe permitir al Administrador de la Plataforma crear, modificar y desactivar las categorías de servicio, indicando para cada una su nombre, su tarifa mínima, su tarifa máxima y su porcentaje de comisión.

## Actores

Administrador de la Plataforma (primario).

## Necesidad

Resuelve el Problema 2 (Confiabilidad operativa y transparencia de tarifa). La tarifa estimada que el Cliente ve antes de publicar (RF-04) necesita un rango de referencia por categoría, y alguien debe definirlo y mantenerlo al día. Sin ese mantenimiento, la referencia de precio queda fija y deja de reflejar el mercado. El porcentaje de comisión también se define por categoría, porque los montos de los tres servicios son muy distintos y un mismo porcentaje no pesa igual en todos.

## Proceso Actual

El precio lo fija cada prestador de forma verbal y empírica ("Calcular tarifa verbal empírica", "Estimar tarifa empíricamente", "Dar cotización de reparación"). No existe una referencia común por tipo de servicio, ni nadie que la mantenga.

## Solución Propuesta

Un catálogo de categorías de servicio a cargo del Administrador de la Plataforma. El sistema inicia con tres categorías: limpieza de tanque séptico, flete y reparación de urgencia. Las categorías activas son las que el Cliente elige al publicar una solicitud (RF-01) y el Prestador de Servicio al registrar su perfil (RF-02), su tarifa mínima y su tarifa máxima forman el rango de tarifa estimada (RF-04), y su porcentaje de comisión es el que usa el cálculo de la comisión (RF-14).

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_fletes.bpmn](../../01-inicio/bpmn/proceso_fletes.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-11: Mantener categorías de servicio

## Criterios de Aceptación

- El sistema no guarda una categoría si falta el nombre, la tarifa mínima, la tarifa máxima o el porcentaje de comisión.
- El sistema no guarda una categoría si la tarifa mínima es menor o igual a ₡0, ni si la tarifa máxima es menor que la tarifa mínima.
- El sistema no guarda una categoría si el porcentaje de comisión es menor que 0 % o mayor que 100 %.
- El sistema no guarda una categoría si el nombre tiene más de 80 caracteres.
- El sistema no guarda una categoría si alguna tarifa o el porcentaje de comisión tiene más de 2 decimales.
- El sistema no permite dos categorías con el mismo nombre.
- Una categoría desactivada deja de ofrecerse al publicar solicitudes y al registrar perfiles, y las solicitudes ya publicadas con esa categoría la conservan.
- Un cambio en la tarifa mínima, en la tarifa máxima o en el porcentaje de comisión se aplica a las solicitudes publicadas después del cambio, y no altera las ya publicadas.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 2.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-10-11
