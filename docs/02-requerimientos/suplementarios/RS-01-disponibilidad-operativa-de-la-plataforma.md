[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos suplementarios)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-19)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Suplementario: RS-01 — Disponibilidad operativa de la plataforma

## Estatus

Deprecado. Lo reemplaza [RS-03](RS-03-identificacion-y-autenticacion.md). La disponibilidad pedida se alcanza con facilidad en esta etapa del proyecto y no condiciona el diseño, mientras que la identificación y autenticación de clientes y prestadores sí lo hace.

## Contexto

Los tres servicios que atiende ChambApp (limpieza de tanque séptico, flete y reparación de urgencia) se solicitan frecuentemente fuera de horario de oficina y con carácter urgente, como lo muestran los eventos de inicio "Rebalse u olor detectado", "Necesidad de transporte" y "Fuga o avería urgente" en los procesos modelados.

## Requerimiento

El sistema deberá mantener un tiempo de actividad (uptime) mínimo del 99.0% dentro de la franja horaria de 6:00 a.m. a 10:00 p.m., hora de Costa Rica.

## Justificación

Categoría FURPS+: Fiabilidad — disponibilidad. Si el sistema falla durante una emergencia doméstica, el cliente vuelve de inmediato al proceso manual por referidos, y la plataforma pierde la transacción y la confianza del cliente.

## Implicaciones

Requiere monitoreo de disponibilidad e infraestructura con redundancia durante la franja horaria definida. Impacta el diseño de la arquitectura de despliegue que se abordará en el PC2.

## Alternativas Consideradas

Garantizar disponibilidad 24/7 desde el lanzamiento. Se descarta para el alcance de este entregable por el costo de infraestructura que implica, dejándolo como mejora futura.

## Decisión

Se acepta el requerimiento con el umbral del 99.0% en el horario de mayor demanda (6:00 a.m.–10:00 p.m.), revisable una vez el sistema esté en producción.

## Requerimientos funcionales implicados

- RF-01: Publicar solicitud de servicio
- RF-03: Notificar solicitudes a prestadores disponibles
- RF-06: Registrar y mostrar estado del servicio

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md); ISO/IEC 25010:2023 (SQuaRE).

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-09-19
