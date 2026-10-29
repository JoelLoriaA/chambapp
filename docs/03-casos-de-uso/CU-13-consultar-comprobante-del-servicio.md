# Caso de Uso

## Título del Caso de Uso
CU-13 — Consultar comprobante del servicio

## Descripción
Permite al Cliente y al Prestador de Servicio que participaron en un servicio completado consultar su comprobante. El Cliente ve el monto que pagó y cómo lo pagó; el Prestador de Servicio ve además la comisión de la plataforma y el monto que le corresponde. Un servicio cancelado no tiene comprobante.

Atiende el requerimiento funcional [RF-08](../02-requerimientos/funcionales/RF-08-generar-comprobante-del-servicio.md) (Generar comprobante del servicio, Problema 2).

Issue de construcción: [#23](https://github.com/JoelLoriaA/chambapp-if6100/issues/23).

## Actores
- **Primarios**: Cliente, Prestador de Servicio
- **Secundarios**: Ninguno

## Precondiciones
- El usuario tiene una sesión iniciada (CU-09).
- El usuario participó como Cliente o como Prestador de Servicio en al menos un servicio en estado "Completado" (CU-05), salvo en el caso descrito en FA-01.

## Postcondiciones
**Éxito (flujo principal y FA-02):**
- El usuario consultó el comprobante del servicio.
- La consulta no modifica el servicio ni el comprobante.

**Sin comprobante (FA-01 y FA-03):**
- No se muestra ningún comprobante.

## Flujo Principal
1. El **Cliente** selecciona un servicio completado desde su historial de servicios (CU-12).
2. El sistema verifica que el **Cliente** participó en el servicio.
3. El sistema muestra el comprobante con la categoría, la fecha, el nombre del **Prestador de Servicio**, la tarifa final y el método de pago, con la marca y los últimos cuatro dígitos de la tarjeta cuando el pago fue con tarjeta.
4. El **Cliente** revisa el comprobante.

## Flujos Alternativos
### FA-01: El servicio fue cancelado
1. El usuario selecciona un servicio en estado "Cancelado" (paso 1 del flujo principal).
2. El sistema informa que el servicio fue cancelado y que no tiene comprobante.
3. El caso de uso termina.

### FA-02: El Prestador de Servicio consulta el comprobante
1. El **Prestador de Servicio** selecciona un servicio completado desde su historial de servicios (CU-12) (paso 1 del flujo principal).
2. El sistema verifica que el **Prestador de Servicio** participó en el servicio.
3. El sistema muestra los mismos datos del paso 3 del flujo principal, con el nombre del **Cliente** en lugar del nombre del Prestador de Servicio, más el porcentaje y el monto de la comisión de la plataforma (RF-14) y el monto que le corresponde.
4. El caso de uso continúa en el paso 4 del flujo principal.

### FA-03: El usuario no participó en el servicio
1. El usuario intenta consultar el comprobante de un servicio en el que no participó (paso 2 del flujo principal).
2. El sistema no muestra el comprobante e informa que no tiene acceso a ese servicio.
3. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-13.png)

## Requerimientos Especiales
- El comprobante está disponible en menos de 5 segundos después de que el servicio cambie a estado "Completado" (criterio de aceptación de RF-08).
- El comprobante del Prestador de Servicio incluye el porcentaje y el monto de la comisión y el monto que le corresponde; el del Cliente no los incluye (criterios de aceptación de RF-08).
- Solo el Cliente y el Prestador de Servicio que participaron en el servicio pueden consultar su comprobante (criterio de aceptación de RF-08).
- Un servicio cancelado no genera comprobante (criterio de aceptación de RF-08).
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md): el comprobante nunca muestra el número completo de la tarjeta, solo la marca y los últimos cuatro dígitos.

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-13-consultar-comprobante-del-servicio.feature`](../04-pruebas/CU-13-consultar-comprobante-del-servicio.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Andrea Chaves Rojas selecciona SOL-0217 (Reparación de urgencia, completada el 14 oct 2026 por Jorge Brenes Campos, tarifa final ₡30 000, Visa terminada en 4821). | Ve la categoría, la fecha, el nombre de Jorge, ₡30 000 y "Visa •••• 4821". No ve la comisión. |
| **FA-01:** Andrea selecciona SOL-0198, cancelada el 2 oct 2026. | Se informa que el servicio fue cancelado y no tiene comprobante. |
| **FA-02:** Jorge Brenes Campos selecciona SOL-0217. | Ve los mismos datos con el nombre de Andrea, la comisión de 15 % (₡4 500) y el monto que le corresponde, ₡25 500. |
| **FA-03:** Carlos Méndez Solano, que no participó en SOL-0217, intenta consultar su comprobante. | No se muestra el comprobante y se informa que no tiene acceso. |

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-10-24
