[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-02 — Registrar perfil de prestador

## Descripción

El sistema debe permitir al Prestador de Servicio registrar un perfil indicando la(s) categoría(s) que ofrece, su zona de cobertura geográfica y su disponibilidad horaria.

## Actores

Prestador de Servicio (primario).

## Necesidad

Resuelve el Problema 1 (Descubrimiento y confianza). Ningún prestador cuenta hoy con un registro visible para nuevos clientes; su alcance depende exclusivamente de contactos previos.

## Proceso Actual

En ninguno de los tres procesos existe un registro del prestador. El cliente accede a él únicamente si ya tiene su número guardado de una transacción anterior o si alguien se lo recomienda directamente ("Buscar recomendado por cuenta propia", "Buscar fontanero barato en contactos").

## Solución Propuesta

Un formulario de registro que capture categoría, zona de cobertura y disponibilidad, y active el perfil en el catálogo de prestadores del sistema.

## Documentos de Referencia

- proceso_septico.bpmn
- proceso_fletes.bpmn
- proceso_emergencias.bpmn

## Casos de Uso Relacionados

- CU-02: Registrar perfil de prestador

## Criterios de Aceptación

- El sistema no activa el perfil si falta la categoría o la zona de cobertura.
- El prestador puede editar su disponibilidad en cualquier momento después del registro inicial.

## Referencias

Documento de Descripción del Problema (Fase 0), Problema 1.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
