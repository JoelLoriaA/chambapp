# Plantilla de Caso de Uso

## Título del Caso de Uso
CU-01 — Publicar solicitud de servicio

## Descripción
Permite al Cliente publicar una solicitud de servicio indicando la categoría (limpieza de tanque séptico, flete o reparación de urgencia), la ubicación del trabajo y una descripción del problema o de la carga a transportar. Antes de confirmar la publicación, el Cliente ve un rango de tarifa estimada calculado según la categoría y la distancia. Al confirmar, la solicitud queda registrada en estado "Pendiente" y visible para los prestadores.

Atiende los requerimientos funcionales RF-01 (Publicar solicitud de servicio, Problema 1) y RF-04 (Mostrar tarifa estimada, Problema 2).

## Actores
- **Primarios**: Cliente
- **Secundarios**: Ninguno

## Precondiciones
- El Cliente tiene la aplicación instalada y en funcionamiento.

## Postcondiciones
**Éxito (flujo principal):**
- La solicitud queda registrada en estado "Pendiente" con su categoría, ubicación y descripción.
- La solicitud queda visible para los prestadores con perfil activo cuya categoría y zona de cobertura coincidan con ella (CU-03).
- El Cliente vio el rango de tarifa estimada antes de confirmar la publicación.

**Falla o cancelación (FA-03):**
- No se registra ninguna solicitud y los datos ingresados se descartan.

## Flujo Principal
1. El Cliente selecciona la opción de publicar una nueva solicitud de servicio.
2. El sistema presenta el formulario de solicitud.
3. El Cliente selecciona la categoría del servicio: limpieza de tanque séptico, flete o reparación de urgencia.
4. El Cliente indica la ubicación del trabajo.
5. El sistema muestra al Cliente el rango de tarifa estimada para la categoría y la distancia indicadas.
6. El Cliente describe el problema o la carga a transportar.
7. El Cliente confirma la publicación de la solicitud.
8. El sistema registra la solicitud en estado "Pendiente", la deja visible para los prestadores y muestra al Cliente la confirmación de la publicación junto con el rango de tarifa estimada.

## Flujos Alternativos
### FA-01: Falta la categoría o la ubicación
1. El Cliente confirma la publicación sin haber seleccionado la categoría o sin haber indicado la ubicación (paso 7 del flujo principal).
2. El sistema no permite confirmar la solicitud e informa cuál de los datos obligatorios falta.
3. El Cliente completa el dato faltante.
4. El caso de uso continúa en el paso 7 del flujo principal.

### FA-02: El Cliente cambia la categoría o la ubicación después de ver la tarifa
1. El Cliente modifica la categoría o la ubicación (después del paso 5 del flujo principal).
2. El sistema muestra al Cliente el rango de tarifa estimada actualizado para los nuevos datos.
3. El caso de uso continúa en el paso 6 del flujo principal.

### FA-03: El Cliente cancela la publicación
1. El Cliente cancela la publicación antes de confirmarla (en cualquier punto entre los pasos 2 y 6 del flujo principal).
2. El sistema descarta los datos ingresados y no registra ninguna solicitud.
3. El caso de uso termina.


## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-01.png)

## Requerimientos Especiales
- El sistema no permite confirmar la solicitud si la categoría o la ubicación no están definidas (criterio de aceptación de RF-01).
- La solicitud queda visible para los prestadores en un plazo no mayor a 30 segundos después de confirmarse (criterio de aceptación de RF-01).
- El rango de tarifa estimada se muestra en menos de 3 segundos después de ingresar la ubicación (criterio de aceptación de RF-04).
- El rango mostrado no difiere en más de un 15 % respecto a la tarifa final acordada, medido sobre una muestra de servicios completados (criterio de aceptación de RF-04).
- RS-02: la ubicación exacta y el teléfono del Cliente permanecen enmascarados para los prestadores hasta que el servicio cambie a estado "Confirmado" (CU-04).
- RS-01: la plataforma mantiene un tiempo de actividad mínimo del 99.0 % entre las 6:00 a. m. y las 10:00 p. m., hora de Costa Rica.

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-01-publicar-solicitud-de-servicio.feature`](../04-pruebas/CU-01-publicar-solicitud-de-servicio.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Andrea Chaves Rojas selecciona la categoría "Reparación de urgencia", indica la ubicación "Cartago, 100 m sur de la Basílica de los Ángeles", describe "Fuga de agua en la tubería del baño" y confirma la publicación. | Antes de confirmar ve un rango de tarifa estimada; al confirmar, la solicitud SOL-0217 queda en estado "Pendiente" con esos tres datos, visible para los prestadores en menos de 30 segundos. |
| **FA-01a:** Andrea indica la ubicación "Turrialba centro" y describe "Traslado de un sofá y una refrigeradora", pero confirma sin seleccionar categoría. | No se permite confirmar, se informa que falta la categoría y no se registra ninguna solicitud. |
| **FA-01b:** Andrea selecciona la categoría "Flete" y describe la misma carga, pero confirma sin indicar ubicación. | No se permite confirmar, se informa que falta la ubicación y no se registra ninguna solicitud. |
| **FA-02:** Andrea selecciona "Flete", indica "Turrialba centro" (rango ₡35 000 a ₡50 000) y luego cambia la ubicación a "Paraíso centro". | El rango se actualiza a ₡28 000 a ₡40 000 y Andrea puede continuar con la descripción. |
| **FA-03:** Andrea completa categoría y ubicación y cancela antes de confirmar. | No se registra ninguna solicitud y los datos ingresados se descartan. |

---

**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-09-19