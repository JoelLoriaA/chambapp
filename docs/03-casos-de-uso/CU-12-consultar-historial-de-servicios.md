# Caso de Uso

## Título del Caso de Uso
CU-12 — Consultar historial de servicios

## Descripción
Permite al Cliente y al Prestador de Servicio consultar la lista de los servicios terminados en los que participaron, sean completados o cancelados, con la categoría, la fecha, el estado, la tarifa final y el nombre de la otra parte de cada uno. Los servicios que todavía están en curso se siguen en CU-05.

En este documento, **el usuario** designa a cualquiera de los dos actores primarios, porque ambos siguen el mismo flujo; la única diferencia es que el Cliente ve el nombre del prestador y el Prestador de Servicio ve el nombre del cliente.

Atiende el requerimiento funcional [RF-13](../02-requerimientos/funcionales/RF-13-consultar-historial-de-servicios.md) (Consultar historial de servicios, Problema 2).

Issue de construcción: [#22](https://github.com/JoelLoriaA/chambapp-if6100/issues/22).

## Actores
- **Primarios**: Cliente, Prestador de Servicio
- **Secundarios**: Ninguno

## Precondiciones
- El usuario tiene una sesión iniciada (CU-09).

## Postcondiciones
- El usuario consultó sus servicios terminados.
- La consulta no modifica ningún servicio.

## Flujo Principal
1. El **usuario** selecciona la opción de consultar su historial de servicios.
2. El sistema reúne los servicios en estado "Completado" o "Cancelado" en los que el usuario participó como Cliente o como Prestador de Servicio.
3. El sistema muestra la lista ordenada del servicio más reciente al más antiguo, con la categoría, la fecha, el estado, la tarifa final y el nombre de la otra parte de cada servicio.
4. El **usuario** selecciona un servicio completado de la lista.
5. El sistema muestra el comprobante del servicio (CU-13).

## Flujos Alternativos
### FA-01: El usuario no tiene servicios terminados
1. El sistema no encuentra servicios completados ni cancelados del usuario (paso 2 del flujo principal).
2. El sistema informa al **usuario** que todavía no tiene servicios en su historial.
3. El caso de uso termina.

### FA-02: El servicio seleccionado está cancelado
1. El **usuario** selecciona un servicio en estado "Cancelado" (paso 4 del flujo principal).
2. El sistema muestra la categoría, la fecha de la cancelación, quién la canceló (CU-15) y el nombre de la otra parte, e indica que el servicio no tiene tarifa final ni comprobante.
3. El caso de uso continúa en el paso 3 del flujo principal.

### FA-03: El usuario consulta solo la lista
1. El **usuario** termina la consulta sin seleccionar ningún servicio (paso 4 del flujo principal).
2. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-12.png)

## Requerimientos Especiales
- El historial muestra únicamente los servicios en los que el usuario participó, incluye los completados y los cancelados con su fecha, y se ordena del más reciente al más antiguo (criterios de aceptación de RF-13).
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), puntos 1 y 2: ninguna persona puede consultar el historial de otra.

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-12-consultar-historial-de-servicios.feature`](../04-pruebas/CU-12-consultar-historial-de-servicios.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Andrea Chaves Rojas consulta su historial, con SOL-0217 (completada el 14 oct 2026, ₡30 000, Jorge Brenes Campos), SOL-0198 (cancelada el 2 oct 2026) y SOL-0150 (completada el 20 sep 2026, ₡85 000), y selecciona SOL-0217. | Ve las tres en ese orden, con sus datos, y luego el comprobante de SOL-0217. No ve servicios de otros clientes. |
| **Flujo Principal (Prestador):** Jorge Brenes Campos consulta su historial. | Ve SOL-0217 con el nombre de la cliente Andrea Chaves Rojas, y no ve SOL-0198 ni SOL-0150, en las que no participó. |
| **FA-01:** Pedro Vargas Ulate, Cliente recién registrado, consulta su historial. | Se informa que todavía no tiene servicios en su historial. |
| **FA-02:** Andrea selecciona SOL-0198, cancelada por ella. | Ve la fecha de cancelación y que la canceló ella, sin tarifa final ni comprobante. |

---

**Documento Preparado Por:** Jorge Paolo Arellano Maroto  
**Fecha:** 2026-10-19
