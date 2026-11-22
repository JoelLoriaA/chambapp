# Caso de Uso

## Título del Caso de Uso
CU-01 — Publicar solicitud de servicio

## Descripción
Permite al Cliente publicar una solicitud de servicio indicando la categoría, elegida entre las categorías de servicio activas, la ubicación del trabajo, una descripción del problema o de la carga a transportar y el método de pago, con tarjeta o en efectivo. Antes de confirmar la publicación, el Cliente ve el rango de tarifa estimada de la categoría, formado por su tarifa mínima y su tarifa máxima. Si el método de pago es con tarjeta, el sistema reserva la tarifa máxima de la categoría ([CU-16](CU-16-pagar-servicio.md)). Al confirmar, la solicitud queda registrada en estado "Pendiente" y visible para los prestadores.

**Versión sin tarjeta:** el pago con tarjeta (flujo principal y FA-05) llega con [CU-16](CU-16-pagar-servicio.md). Mientras tanto, el único método de pago es efectivo (FA-04), que en esa versión es el camino normal, y no se solicita ninguna reserva.

Atiende los requerimientos funcionales [RF-01](../02-requerimientos/funcionales/RF-01-publicar-solicitud-de-servicio.md) (Publicar solicitud de servicio, Problema 1) y [RF-04](../02-requerimientos/funcionales/RF-04-mostrar-tarifa-estimada.md) (Mostrar tarifa estimada, Problema 2).

Issue de construcción: [#11](https://github.com/JoelLoriaA/chambapp-if6100/issues/11).

## Actores
- **Primarios**: Cliente
- **Secundarios**: Ninguno

## Precondiciones
- El Cliente tiene una sesión iniciada ([CU-09](CU-09-iniciar-sesion.md)).
- Existe al menos una categoría de servicio activa ([CU-11](CU-11-mantener-categorias-de-servicio.md)).

## Postcondiciones
**Éxito (flujo principal y FA-04):**
- La solicitud queda registrada en estado "Pendiente", asociada a la cuenta del Cliente, con su categoría, ubicación (cantón del catálogo y detalle de la dirección), descripción y método de pago.
- La solicitud queda visible para los prestadores con perfil activo cuya categoría y zona de cobertura coincidan con ella ([CU-03](CU-03-responder-a-solicitud-disponible.md)).
- El Cliente vio el rango de tarifa estimada de la categoría antes de confirmar la publicación.
- Con pago con tarjeta, la solicitud tiene una reserva aprobada por la tarifa máxima de la categoría ([CU-16](CU-16-pagar-servicio.md)). Con pago en efectivo (FA-04), no tiene reserva.

**Sin publicación (FA-03):**
- No se registra ninguna solicitud y los datos indicados se descartan.

**Cancelación de una solicitud pendiente (FA-06):**
- La solicitud pasa a estado "Cancelada", se conserva en la lista del Cliente y deja de estar visible para los prestadores.

**Contratación ([CU-04](CU-04-contratar-prestador.md)):**
- Cuando el Cliente contrata a un prestador, la solicitud pasa de "Pendiente" a "Contratada": deja de estar visible para los prestadores y ya no se puede cancelar como solicitud pendiente.

## Estados de la solicitud
| Estado | Significado | Cómo se llega a él | Cómo se sale de él |
|--------|-------------|--------------------|--------------------|
| Pendiente | Publicada y visible para los prestadores; todavía sin prestador contratado. | Flujo principal y FA-04 de este caso de uso. | El Cliente la cancela (FA-06) o contrata a un prestador ([CU-04](CU-04-contratar-prestador.md)). |
| Cancelada | El Cliente retiró la solicitud antes de contratar. Estado final. | FA-06. | No sale de este estado. |
| Contratada | El Cliente contrató a un prestador y el servicio quedó "Confirmado". | [CU-04](CU-04-contratar-prestador.md). | No se cancela desde este caso de uso; el seguimiento del servicio es de [CU-05](CU-05-seguir-estado-del-servicio.md) y su cancelación de [CU-15](CU-15-cancelar-servicio.md). |

## Flujo Principal
1. El **Cliente** selecciona la opción de publicar una nueva solicitud de servicio.
2. El sistema muestra las categorías de servicio activas.
3. El **Cliente** elige la categoría del servicio.
4. El sistema muestra al **Cliente** el rango de tarifa estimada de la categoría: su tarifa mínima y su tarifa máxima.
5. El **Cliente** indica la ubicación del trabajo: elige una provincia y un cantón del catálogo de Costa Rica y escribe el detalle de la dirección, obligatorio y de máximo 200 caracteres.
6. El **Cliente** describe el problema o la carga a transportar; la descripción es obligatoria y de máximo 500 caracteres.
7. El **Cliente** elige pagar con tarjeta y selecciona una de sus tarjetas registradas.
8. El **Cliente** confirma la publicación de la solicitud.
9. El sistema solicita la reserva de la tarifa máxima de la categoría en la tarjeta seleccionada, y la reserva se aprueba ([CU-16](CU-16-pagar-servicio.md)).
10. El sistema registra la solicitud en estado "Pendiente", asociada a la cuenta del **Cliente**, la deja visible para los prestadores y muestra al **Cliente** la confirmación de la publicación junto con el rango de tarifa estimada.

## Flujos Alternativos
### FA-01: Falta un dato obligatorio
1. El **Cliente** confirma la publicación sin haber elegido la categoría, sin haber indicado la ubicación (el cantón o el detalle de la dirección), sin haber escrito la descripción o sin haber elegido el método de pago (paso 8 del flujo principal).
2. El sistema no permite confirmar la solicitud e informa cuál de los datos obligatorios falta. Si un texto excede su límite (200 caracteres el detalle de la dirección, 500 la descripción), también lo informa.
3. El **Cliente** completa el dato faltante.
4. El caso de uso continúa en el paso 8 del flujo principal.

### FA-02: El Cliente cambia la categoría después de ver la tarifa
1. El **Cliente** elige otra categoría (después del paso 4 del flujo principal).
2. El sistema muestra al **Cliente** el rango de tarifa estimada de la nueva categoría.
3. El caso de uso continúa en el paso 5 del flujo principal.

### FA-03: El Cliente cancela la publicación
1. El **Cliente** cancela la publicación antes de confirmarla (en cualquier punto entre los pasos 2 y 8 del flujo principal).
2. El sistema descarta los datos indicados y no registra ninguna solicitud.
3. El caso de uso termina.

### FA-04: El Cliente elige pagar en efectivo
1. El **Cliente** elige pagar en efectivo (paso 7 del flujo principal).
2. El **Cliente** confirma la publicación de la solicitud.
3. El sistema registra el pago en efectivo, sin solicitar ninguna reserva ([CU-16](CU-16-pagar-servicio.md), FA-03).
4. El caso de uso continúa en el paso 10 del flujo principal.

### FA-05: La reserva es rechazada
1. La reserva de la tarifa máxima en la tarjeta seleccionada es rechazada (paso 9 del flujo principal).
2. El sistema no publica la solicitud con esa tarjeta, informa al **Cliente** que la tarjeta fue rechazada y le ofrece elegir otra tarjeta registrada o el pago en efectivo ([CU-16](CU-16-pagar-servicio.md), FA-01).
3. El **Cliente** selecciona otra tarjeta, y el caso de uso continúa en el paso 9 del flujo principal; o elige el pago en efectivo, y el caso de uso continúa en el paso 3 de FA-04.

### FA-06: El Cliente cancela una solicitud pendiente
1. El **Cliente** abre la lista de sus solicitudes y elige cancelar una solicitud en estado "Pendiente" (después del paso 10 del flujo principal).
2. El sistema cambia la solicitud a estado "Cancelada", la conserva en la lista del **Cliente** y deja de ofrecerla a los prestadores.
3. Si la solicitud ya no está pendiente (está "Cancelada" o "Contratada"), el sistema informa que solo se puede cancelar una solicitud pendiente y no cambia nada. Una solicitud "Contratada" ya tiene un servicio confirmado; su cancelación es de [CU-15](CU-15-cancelar-servicio.md).
4. Si la solicitud pertenece a otro Cliente, el sistema informa que la solicitud no existe y no cambia nada.
5. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-01.png)

## Requerimientos Especiales
- El sistema no permite confirmar la solicitud si la categoría, la ubicación o la descripción no están definidas, ni sin un método de pago elegido: una tarjeta registrada o efectivo (criterios de aceptación de [RF-01](../02-requerimientos/funcionales/RF-01-publicar-solicitud-de-servicio.md)).
- El detalle de la dirección admite hasta 200 caracteres y la descripción hasta 500; el sistema valida ambos límites al confirmar.
- El pago con tarjeta (flujo principal y FA-05) se construye con [CU-16](CU-16-pagar-servicio.md); hasta entonces solo se ofrece efectivo.
- La solicitud publicada queda asociada a la cuenta del Cliente que la publicó (criterio de aceptación de [RF-01](../02-requerimientos/funcionales/RF-01-publicar-solicitud-de-servicio.md)).
- La solicitud queda visible para los prestadores en un plazo no mayor a 30 segundos después de confirmarse (criterio de aceptación de [RF-01](../02-requerimientos/funcionales/RF-01-publicar-solicitud-de-servicio.md)).
- Las categorías que se ofrecen son las activas que mantiene el Administrador de la Plataforma ([RF-12](../02-requerimientos/funcionales/RF-12-mantener-categorias-de-servicio.md)).
- El rango de tarifa estimada se muestra en menos de 3 segundos después de que el Cliente elige la categoría, y coincide con la tarifa mínima y la tarifa máxima vigentes de la categoría (criterios de aceptación de [RF-04](../02-requerimientos/funcionales/RF-04-mostrar-tarifa-estimada.md)).
- Con pago con tarjeta, la reserva es por la tarifa máxima de la categoría, y si se rechaza, la solicitud no se publica con esa tarjeta ([CU-16](CU-16-pagar-servicio.md)).
- Solo se puede cancelar una solicitud en estado "Pendiente"; una solicitud "Cancelada" o "Contratada" no se puede cancelar desde este caso de uso (FA-06).
- [RS-02](../02-requerimientos/suplementarios/RS-02-privacidad-y-retencion-de-contacto-hasta-confirmacion.md): la ubicación exacta y el teléfono del Cliente permanecen enmascarados para los prestadores hasta que el servicio cambie a estado "Confirmado" ([CU-04](CU-04-contratar-prestador.md)).

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-01-publicar-solicitud-de-servicio.feature`](../04-pruebas/CU-01-publicar-solicitud-de-servicio.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Andrea Chaves Rojas elige la categoría "Reparación de urgencia", indica la ubicación "Cartago, 100 m sur de la Basílica de los Ángeles", describe "Fuga de agua en la tubería del baño", elige pagar con la tarjeta Visa terminada en 4821 y confirma la publicación. | Antes de confirmar ve el rango ₡20 000 a ₡45 000; se reservan ₡45 000 en la Visa terminada en 4821; la solicitud SOL-0217 queda en estado "Pendiente" con esos datos, visible para los prestadores en menos de 30 segundos. |
| **FA-01a:** Andrea indica la ubicación "Turrialba centro", describe "Traslado de un sofá y una refrigeradora", elige efectivo y confirma sin elegir categoría. | No se permite confirmar, se informa que falta la categoría y no se registra ninguna solicitud. |
| **FA-01b:** Andrea elige "Flete", describe la misma carga, elige efectivo y confirma sin indicar ubicación. | No se permite confirmar, se informa que falta la ubicación y no se registra ninguna solicitud. |
| **FA-01c:** Andrea elige "Flete", indica "Turrialba centro", describe la carga y confirma sin elegir método de pago. | No se permite confirmar, se informa que falta el método de pago y no se registra ninguna solicitud. |
| **FA-01d:** Andrea elige "Flete", el cantón Turrialba, escribe el detalle "Turrialba centro", elige efectivo y confirma sin escribir ninguna descripción. | No se permite confirmar, se informa que falta la descripción y no se registra ninguna solicitud. |
| **FA-01e:** Andrea elige "Flete", el cantón Turrialba, describe la carga, elige efectivo y confirma sin escribir el detalle de la dirección. | No se permite confirmar, se informa que falta el detalle de la dirección y no se registra ninguna solicitud. |
| **FA-01f:** Andrea elige "Flete", escribe el detalle "Turrialba centro", describe la carga y elige efectivo, pero el cantón enviado no pertenece al catálogo de ubicaciones. | No se permite confirmar, se informa que la ubicación no es válida y no se registra ninguna solicitud. |
| **FA-01g:** Andrea escribe un detalle de dirección de 201 caracteres o una descripción de 501 caracteres y confirma. | No se permite confirmar, se informa cuál texto excede su límite y no se registra ninguna solicitud. |
| **FA-01h:** Andrea escribe un detalle de dirección de exactamente 200 caracteres o una descripción de exactamente 500 caracteres y confirma. | La solicitud queda registrada en estado "Pendiente" con pago en efectivo. |
| **FA-02:** Andrea elige "Flete" (rango ₡25 000 a ₡50 000) y luego cambia a "Limpieza de tanque séptico". | El rango se actualiza a ₡60 000 a ₡120 000 y Andrea puede continuar con la ubicación. |
| **FA-03:** Andrea elige la categoría, indica la ubicación y cancela antes de confirmar. | No se registra ninguna solicitud y los datos indicados se descartan. |
| **FA-04:** Andrea publica una solicitud de "Flete" en "Turrialba centro" con pago en efectivo. | La solicitud SOL-0245 queda en estado "Pendiente" con pago en efectivo y sin ninguna reserva. |
| **FA-05:** Andrea elige la Mastercard terminada en 7710, la reserva es rechazada y luego elige la Visa terminada en 4821. | La solicitud no se publica con la 7710; con la 4821 se reservan ₡45 000 y la solicitud se publica. |
| **FA-06a:** Andrea cancela la solicitud SOL-0245, que está en estado "Pendiente". | La solicitud queda en estado "Cancelada", sigue en la lista de Andrea y deja de estar disponible para los prestadores. |
| **FA-06b:** Andrea intenta cancelar de nuevo la solicitud SOL-0245, que ya está cancelada. | Se informa que solo se puede cancelar una solicitud pendiente y no cambia nada. |
| **FA-06c:** Andrea intenta cancelar una solicitud que pertenece a otra Cliente. | Se informa que la solicitud no existe y no cambia nada. |
| **FA-06d:** Con SOL-0217 en estado "Contratada" (Jorge Brenes Campos), Andrea intenta cancelarla. | El sistema no permite la cancelación, informa que solo se puede cancelar una solicitud pendiente y SOL-0217 sigue "Contratada". |

---

**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-10-25
