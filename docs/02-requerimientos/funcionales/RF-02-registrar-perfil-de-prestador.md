[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-02 — Registrar perfil de prestador

## Descripción

El sistema debe permitir que una persona registre un perfil de Prestador de Servicio indicando su nombre completo, su número de identificación, su teléfono, su correo electrónico, una contraseña, una fotografía de su documento de identidad, una fotografía de perfil, la cuenta bancaria en la que recibirá sus liquidaciones, las categorías de servicio que ofrece, su zona de cobertura geográfica y su disponibilidad horaria.

## Actores

Prestador de Servicio (primario).

## Necesidad

Resuelve el Problema 1 (Descubrimiento y confianza). Ningún prestador cuenta hoy con un registro visible para nuevos clientes; su alcance depende exclusivamente de contactos previos. Además, para que el cliente pueda confiar en un prestador que no conoce, el registro debe dejar constancia de quién es.

## Proceso Actual

En ninguno de los tres procesos existe un registro del prestador. El cliente accede a él únicamente si ya tiene su número guardado de una transacción anterior o si alguien se lo recomienda directamente ("Buscar recomendado por cuenta propia", "Buscar fontanero barato en contactos").

## Solución Propuesta

Un registro de perfil que capture los datos de identidad, las categorías, la zona de cobertura y la disponibilidad, y deje el perfil en estado "Pendiente de verificación" hasta que el Administrador de la Plataforma lo apruebe (RF-11). Las categorías que se ofrecen son las que mantiene el Administrador de la Plataforma (RF-12).

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_fletes.bpmn](../../01-inicio/bpmn/proceso_fletes.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-02: Registrar perfil de prestador
- CU-14: Editar disponibilidad

## Criterios de Aceptación

- El sistema no registra el perfil si falta el nombre completo, el número de identificación, el teléfono, el correo electrónico, la contraseña, la fotografía del documento de identidad, la fotografía de perfil, la cuenta bancaria, la categoría o la zona de cobertura.
- El sistema no registra el perfil si el correo electrónico o el número de identificación ya pertenecen a otro perfil.
- El perfil registrado queda en estado "Pendiente de verificación".
- El Prestador de Servicio con perfil en estado "Activo" puede modificar su disponibilidad horaria.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 1 y visión del sistema.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
