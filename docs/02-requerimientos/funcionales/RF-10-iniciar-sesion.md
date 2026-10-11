[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-10 — Iniciar sesión

## Descripción

El sistema debe permitir que un Cliente, un Prestador de Servicio o un Administrador de la Plataforma inicie sesión con el correo electrónico y la contraseña de su cuenta.

## Actores

Cliente (primario); Prestador de Servicio (primario); Administrador de la Plataforma (primario).

## Necesidad

Resuelve el Problema 1 (Descubrimiento y confianza). Publicar una solicitud, responderla o verificar a un prestador son acciones que deben quedar a nombre de una persona identificada. Si cualquiera pudiera ejecutarlas sin identificarse, las solicitudes, las calificaciones y los comprobantes no serían atribuibles a nadie.

## Proceso Actual

En los tres procesos nadie comprueba quién está al otro lado. El prestador atiende a quien lo llame ("Llamar por teléfono a prestador") y el cliente recibe a quien llegue, sin ningún medio para confirmar que es la persona con la que acordó el servicio.

## Solución Propuesta

Un inicio de sesión que compare el correo electrónico y la contraseña indicados con los de una cuenta registrada, y que a partir de ese momento atribuya a esa cuenta las acciones que la persona realice. La cuenta del Administrador de la Plataforma existe desde la puesta en marcha del sistema; su registro queda fuera del alcance.

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_fletes.bpmn](../../01-inicio/bpmn/proceso_fletes.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-09: Iniciar sesión

## Criterios de Aceptación

- El sistema inicia la sesión cuando el correo electrónico pertenece a una cuenta registrada y la contraseña coincide con la de esa cuenta.
- El sistema rechaza el inicio de sesión cuando el correo electrónico no pertenece a ninguna cuenta o la contraseña no coincide, sin indicar cuál de los dos datos es incorrecto.
- Después de iniciar sesión, las solicitudes, respuestas y calificaciones que la persona registre quedan asociadas a su cuenta.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 1.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-10-11
