[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos suplementarios)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-19)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Suplementario: RS-02 — Privacidad y retención de contacto hasta confirmación

## Estatus

Propuesto

## Contexto

El modelo de negocio de ChambApp depende de cobrar una comisión por cada transacción intermediada. Si el cliente y el prestador pueden contactarse directamente antes de confirmar el servicio en la plataforma, pueden concretar la transacción por fuera y la plataforma pierde su comisión. Este requerimiento también responde al Problema 3: dar al cliente comunicación directa con el prestador, pero solo dentro de un canal controlado por el sistema.

## Requerimiento

El sistema deberá enmascarar el número de teléfono y la ubicación exacta del Prestador y del Cliente, mostrando esta información solo después de que el servicio cambie a estado "Confirmado".

## Justificación

Categoría FURPS+: Funcionalidad — seguridad de la información. Sin este control, la plataforma no puede sostener su modelo de comisión por intermediación.

## Implicaciones

Requiere un servicio de mensajería interna o un número intermediario dentro de la aplicación, en lugar de exponer datos de contacto directos antes de la confirmación.

## Alternativas Consideradas

Mostrar los datos de contacto completos desde la primera respuesta del prestador. Se descarta porque elimina el incentivo económico de completar la transacción dentro de la plataforma.

## Decisión

Se acepta enmascarar los datos de contacto hasta la confirmación del servicio (CU-04).

## Requerimientos funcionales implicados

- RF-01: Publicar solicitud de servicio (CU-01)
- RF-03: Notificar solicitudes a prestadores disponibles (CU-03)
- RF-05: Contratar prestador (CU-04)

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 3; ISO/IEC 25010:2023 (SQuaRE).

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
