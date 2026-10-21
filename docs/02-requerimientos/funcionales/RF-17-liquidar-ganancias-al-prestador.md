[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos funcionales)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-20)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Funcional: RF-17 — Liquidar ganancias al prestador

## Descripción

El sistema debe calcular cada semana la liquidación de cada Prestador de Servicio, restando a lo cobrado con tarjeta por sus servicios completados las comisiones retenidas y su saldo pendiente, y solicitar al procesador de pagos la transferencia del monto resultante a la cuenta bancaria del prestador.

## Actores

Prestador de Servicio (primario); Procesador de pagos (secundario, sistema externo).

## Necesidad

Resuelve el Problema 4 (Sostenibilidad de la intermediación). Cuando el cliente paga con tarjeta, el dinero pasa por la plataforma y el prestador debe recibirlo. Al mismo tiempo, la plataforma necesita recuperar las comisiones de los servicios pagados en efectivo, que el prestador cobró completos.

## Proceso Actual

Hoy el prestador recibe el pago completo en el momento ("Pagar en efectivo o SINPE Móvil", "Pagar tarifa al fletero", "Pagar en efectivo al terminar", "Recibir pago sin entregar comprobante"), y no existe ningún mecanismo para que un tercero reciba una parte por haberle conseguido el cliente.

## Solución Propuesta

Una liquidación semanal por prestador, con cierre cada lunes a las 4:00 a. m., que cubre los servicios completados desde el cierre anterior. El sistema suma lo cobrado con tarjeta, resta las comisiones retenidas y el saldo pendiente por servicios en efectivo (RF-14), y solicita al procesador de pagos la transferencia del resultado a la cuenta bancaria registrada en el perfil (RF-02). El Prestador de Servicio consulta sus liquidaciones.

## Documentos de Referencia

- [proceso_septico.bpmn](../../01-inicio/bpmn/proceso_septico.bpmn)
- [proceso_fletes.bpmn](../../01-inicio/bpmn/proceso_fletes.bpmn)
- [proceso_emergencias.bpmn](../../01-inicio/bpmn/proceso_emergencias.bpmn)

## Casos de Uso Relacionados

- CU-17: Liquidar ganancias al prestador

## Criterios de Aceptación

- La liquidación se calcula cada lunes a las 4:00 a. m., hora de Costa Rica, y cubre los servicios completados desde el lunes anterior a la misma hora.
- El monto de la liquidación es lo cobrado con tarjeta, menos las comisiones retenidas, menos el saldo pendiente.
- Cuando el monto es positivo, el sistema solicita la transferencia a la cuenta bancaria del Prestador de Servicio y su saldo pendiente queda en ₡0.
- Cuando el monto es negativo, no se hace ninguna transferencia y la diferencia queda como saldo pendiente para la siguiente liquidación.
- El Prestador de Servicio puede consultar cada liquidación con el detalle de los servicios, las comisiones y el saldo descontado.

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 4.

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-10-13
