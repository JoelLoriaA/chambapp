# Caso de Uso

## Título del Caso de Uso
CU-07 — Consultar comisiones

## Descripción
Permite al Administrador de la Plataforma consultar las comisiones de la plataforma de los servicios completados en un rango de fechas, filtradas opcionalmente por categoría, con su total. Las comisiones incluyen las retenidas en los pagos con tarjeta y las registradas como saldo pendiente del Prestador de Servicio en los pagos en efectivo.

Atiende el requerimiento funcional [RF-14](../02-requerimientos/funcionales/RF-14-calcular-comision-de-la-plataforma.md) (Calcular comisión de la plataforma, Problema 4).

Issue de construcción: [#17](https://github.com/JoelLoriaA/chambapp-if6100/issues/17).

## Actores
- **Primarios**: Administrador de la Plataforma
- **Secundarios**: Ninguno

## Precondiciones
- El Administrador de la Plataforma tiene una sesión iniciada ([CU-09](CU-09-iniciar-sesion.md)).

## Postcondiciones
**Éxito (flujo principal y FA-03):**
- El Administrador de la Plataforma obtuvo las comisiones de los servicios completados en el rango consultado, con su total.
- La consulta no modifica ningún servicio ni ninguna comisión.

**Sin resultados (FA-01 y FA-02):**
- No se muestra ninguna comisión.

## Flujo Principal
1. El **Administrador de la Plataforma** selecciona la opción de consultar comisiones.
2. El **Administrador de la Plataforma** indica un rango de fechas.
3. El sistema muestra los servicios en estado "Completado" dentro del rango, cada uno con su categoría, su fecha, su tarifa final, su método de pago y su comisión, indicando si la comisión quedó retenida (pago con tarjeta) o como saldo pendiente del **Prestador de Servicio** (pago en efectivo).
4. El sistema muestra el total de comisiones del rango, junto con el total de las retenidas y el de las registradas como saldo pendiente.

## Flujos Alternativos
### FA-01: No hay servicios completados en el rango
1. El **Administrador de la Plataforma** indica un rango de fechas en el que no hay servicios en estado "Completado" (paso 2 del flujo principal).
2. El sistema informa que no hay servicios completados en ese rango y muestra un total de comisiones de ₡0.
3. El **Administrador de la Plataforma** modifica el rango de fechas, y el caso de uso continúa en el paso 3 del flujo principal; o sale de la consulta, y el caso de uso termina.

### FA-02: Rango de fechas inválido
1. El **Administrador de la Plataforma** indica una fecha de inicio posterior a la fecha de fin (paso 2 del flujo principal).
2. El sistema no muestra resultados e informa que la fecha de inicio no puede ser posterior a la fecha de fin.
3. El **Administrador de la Plataforma** corrige el rango de fechas.
4. El caso de uso continúa en el paso 3 del flujo principal.

### FA-03: El Administrador de la Plataforma filtra por categoría
1. El **Administrador de la Plataforma** elige una categoría de servicio (después del paso 4 del flujo principal).
2. El sistema muestra solo las comisiones de los servicios completados de esa categoría dentro del rango, con sus totales.
3. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-07.png)

## Requerimientos Especiales
- La comisión es igual a la tarifa final multiplicada por el porcentaje de comisión que tenía la categoría cuando se publicó la solicitud (criterio de aceptación de [RF-14](../02-requerimientos/funcionales/RF-14-calcular-comision-de-la-plataforma.md)).
- Cuando el pago fue con tarjeta, la comisión queda registrada como retenida; cuando fue en efectivo, se suma al saldo pendiente del Prestador de Servicio (criterios de aceptación de [RF-14](../02-requerimientos/funcionales/RF-14-calcular-comision-de-la-plataforma.md)).
- Un servicio cancelado no genera comisión y no aparece en la consulta (criterio de aceptación de [RF-14](../02-requerimientos/funcionales/RF-14-calcular-comision-de-la-plataforma.md), [CU-15](CU-15-cancelar-servicio.md)).
- El Administrador de la Plataforma puede consultar las comisiones de un rango de fechas, filtradas por categoría, con su total (criterio de aceptación de [RF-14](../02-requerimientos/funcionales/RF-14-calcular-comision-de-la-plataforma.md)).
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), punto 2: la consulta de comisiones está disponible solo para el Administrador de la Plataforma.
- Los montos se expresan en colones (₡).

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-07-consultar-comisiones.feature`](../04-pruebas/CU-07-consultar-comisiones.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Laura Castro Mora, Administradora, consulta del 2026-09-01 al 2026-09-15, con SOL-0103 (Flete, ₡35 000, efectivo), SOL-0110 (Limpieza de tanque séptico, ₡60 000, tarjeta) y SOL-0121 (Reparación de urgencia, ₡25 000, tarjeta) completados. | Se listan los tres servicios con comisiones de ₡4 200 (saldo pendiente), ₡6 000 (retenida) y ₡3 750 (retenida); total ₡13 950, retenidas ₡9 750 y saldo pendiente ₡4 200. |
| **FA-01:** Laura consulta del 2026-08-01 al 2026-08-15, sin servicios completados. | Se informa que no hay servicios completados y el total mostrado es ₡0. |
| **FA-02:** Laura indica inicio 2026-09-15 y fin 2026-09-01. | No se muestran resultados y se informa que la fecha de inicio no puede ser posterior a la de fin. |
| **FA-03:** Laura filtra el rango del 2026-09-01 al 2026-09-15 por la categoría "Flete". | Se muestra solo SOL-0103, con la comisión de ₡4 200 como saldo pendiente y un total de ₡4 200. |

---

**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-10-25
