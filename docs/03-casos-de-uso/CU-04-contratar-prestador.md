# Caso de Uso

## Título del Caso de Uso
CU-04 — Contratar prestador

## Descripción
Permite al Cliente comparar a los prestadores que respondieron a su solicitud, con el nombre, la fotografía de perfil, la calificación promedio y la tarifa propuesta de cada uno, y contratar directamente a uno de ellos, sin necesidad de un tercero que gestione la contratación. Al contratar, el servicio pasa a estado "Confirmado" y el Cliente y el Prestador de Servicio contratado pueden ver los datos de contacto del otro.

Atiende el requerimiento funcional [RF-05](../02-requerimientos/funcionales/RF-05-contratar-prestador.md) (Contratar prestador, Problema 3).

Issue de construcción: [#14](https://github.com/JoelLoriaA/chambapp-if6100/issues/14).

## Actores
- **Primarios**: Cliente
- **Secundarios**: Prestador de Servicio

## Precondiciones
- El Cliente tiene una sesión iniciada ([CU-09](CU-09-iniciar-sesion.md)).
- El Cliente publicó una solicitud de servicio ([CU-01](CU-01-publicar-solicitud-de-servicio.md)) que se encuentra en estado "Pendiente", salvo en el caso descrito en FA-04.
- Al menos un Prestador de Servicio respondió a la solicitud ([CU-03](CU-03-responder-a-solicitud-disponible.md)), salvo en el caso descrito en FA-02.

## Postcondiciones
**Éxito (flujo principal):**
- El servicio queda en estado "Confirmado" con un único Prestador de Servicio contratado.
- La tarifa final del servicio es la tarifa propuesta por el Prestador de Servicio contratado; es la que se cobra o se paga en efectivo al completarse ([CU-05](CU-05-seguir-estado-del-servicio.md)).
- El Prestador de Servicio contratado fue notificado de la contratación.
- Las respuestas de los demás prestadores quedan descartadas.
- El Cliente y el Prestador de Servicio contratado pueden ver el teléfono y la ubicación exacta del otro.

**Sin contratación (FA-01, FA-02 y FA-03):**
- La solicitud continúa en estado "Pendiente", sin ningún prestador contratado.

**Sin cambios (FA-04):**
- El servicio se mantiene en estado "Confirmado" con el prestador original y no se contrata a ningún otro prestador.

## Flujo Principal
1. El **Cliente** abre su solicitud publicada.
2. El sistema muestra la lista de prestadores que respondieron, con el nombre, la fotografía de perfil, la calificación promedio y la tarifa propuesta de cada uno, junto con el rango de tarifa estimada de la categoría.
3. El **Cliente** compara a los prestadores de la lista.
4. El **Cliente** selecciona al prestador que prefiere.
5. El sistema muestra el resumen de la contratación (prestador, categoría de servicio y tarifa propuesta) y solicita la confirmación del **Cliente**.
6. El **Cliente** confirma la contratación.
7. El sistema cambia el estado del servicio a "Confirmado" y notifica la contratación al **Prestador de Servicio** contratado.
8. El sistema descarta las respuestas de los demás prestadores.
9. El **Cliente** ve el teléfono y la ubicación exacta del **Prestador de Servicio** contratado.
10. El **Prestador de Servicio** contratado recibe la notificación y ve el teléfono y la ubicación exacta del **Cliente**.

## Flujos Alternativos
### FA-01: El Cliente no confirma la contratación
1. El **Cliente** vuelve a la lista en lugar de confirmar el resumen (paso 6 del flujo principal).
2. El sistema mantiene la solicitud en estado "Pendiente" con la lista de prestadores intacta y no notifica a ningún prestador.
3. El caso de uso continúa en el paso 3 del flujo principal.

### FA-02: Ningún prestador ha respondido todavía
1. El **Cliente** abre su solicitud publicada (paso 1 del flujo principal).
2. El sistema informa que aún no hay prestadores que hayan respondido y mantiene la solicitud en estado "Pendiente".
3. El caso de uso termina; el **Cliente** puede volver a abrir la solicitud más tarde.

### FA-03: El prestador seleccionado ya no está disponible
1. El **Cliente** confirma la contratación (paso 6 del flujo principal).
2. El sistema informa que el prestador seleccionado ya no está disponible y no confirma el servicio.
3. El sistema muestra nuevamente la lista con los prestadores restantes y la solicitud continúa en estado "Pendiente".
4. El caso de uso continúa en el paso 3 del flujo principal.

**Nota (cobertura provisional):** en la construcción actual, "el prestador seleccionado ya no está disponible" significa que su respuesta ya no está pendiente o no pertenece a la solicitud. La comprobación del horario de disponibilidad del perfil queda diferida a [CU-14](CU-14-editar-disponibilidad.md) (brecha 5 de [brechas-de-requerimientos.md](../07-construccion/brechas-de-requerimientos.md)).

### FA-04: El Cliente intenta contratar a un segundo prestador
1. El **Cliente** abre una solicitud que ya tiene un prestador contratado e intenta contratar a otro prestador para la misma solicitud.
2. El sistema impide la contratación e informa que la solicitud ya tiene un prestador contratado.
3. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-04.png)

## Requerimientos Especiales
- El sistema muestra, por cada prestador que respondió a la solicitud, su nombre, su fotografía de perfil, su calificación promedio y su tarifa propuesta (criterio de aceptación de [RF-05](../02-requerimientos/funcionales/RF-05-contratar-prestador.md)).
- El sistema muestra el rango de tarifa estimada junto a la tarifa propuesta por cada prestador (criterio de aceptación de [RF-04](../02-requerimientos/funcionales/RF-04-mostrar-tarifa-estimada.md)).
- El sistema impide que el Cliente contrate a más de un prestador para la misma solicitud (criterio de aceptación de [RF-05](../02-requerimientos/funcionales/RF-05-contratar-prestador.md)).
- Al contratar, el servicio pasa a estado "Confirmado", el sistema notifica al prestador contratado y descarta las respuestas de los demás prestadores (criterio de aceptación de [RF-05](../02-requerimientos/funcionales/RF-05-contratar-prestador.md)).
- [RS-02](../02-requerimientos/suplementarios/RS-02-privacidad-y-retencion-de-contacto-hasta-confirmacion.md): el teléfono y la ubicación exacta del Cliente y del Prestador de Servicio permanecen enmascarados hasta que el servicio cambie a estado "Confirmado".
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), punto 6: el nombre completo y la fotografía de perfil que ve el Cliente son los que verificó el Administrador de la Plataforma ([CU-10](CU-10-verificar-prestador.md)).
- **Datos de contacto en la construcción actual (cobertura provisional):** mientras no existan los perfiles del Cliente ([CU-08](CU-08-registrar-cuenta-de-cliente.md)) y del Prestador de Servicio ([CU-02](CU-02-registrar-perfil-de-prestador.md)), el Cliente y el Prestador contratado ven el correo electrónico de la cuenta del otro, y el Prestador ve además la ubicación exacta de la solicitud (cantón y detalle de la dirección). El nombre, la fotografía, la calificación y el teléfono se agregan cuando existan esos perfiles.
- **Aviso al prestador (decisión 4e del issue #34):** el aviso de la contratación es una lista dentro de la aplicación que se refresca sola; el Prestador de Servicio ve el servicio confirmado en su lista de servicios sin recargar. No hay notificaciones push ni correo.
- La respuesta de cada prestador se registra en [CU-03](CU-03-responder-a-solicitud-disponible.md); al contratar, la respuesta elegida queda aceptada, las demás quedan descartadas y la solicitud pasa a estado "Contratada" (deja de estar "Pendiente").

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-04-contratar-prestador.feature`](../04-pruebas/CU-04-contratar-prestador.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Andrea Chaves Rojas, con la solicitud SOL-0217 (Reparación de urgencia, Cartago, rango ₡20 000 a ₡45 000) y tres prestadores que respondieron, compara a Luis Mora Solano (4.8, ₡28 000), Jorge Brenes Campos (4.5, ₡30 000) y Marco Solís Vega (4.2, ₡22 000), selecciona a Jorge y confirma. | Ve el nombre, la fotografía de perfil, la calificación y la tarifa de cada uno; el servicio de SOL-0217 queda "Confirmado" con Jorge; Jorge es notificado; las respuestas de Luis y Marco quedan descartadas; Andrea y Jorge ven el teléfono y la ubicación del otro. |
| **FA-01:** Andrea selecciona a Jorge y vuelve sin confirmar. | La solicitud sigue "Pendiente", la lista conserva a los tres prestadores y nadie recibe notificación. |
| **FA-02:** Andrea abre la solicitud SOL-0220 (Flete, Turrialba) sin respuestas. | El sistema informa que aún no hay respuestas y la solicitud sigue "Pendiente". |
| **FA-03:** Jorge cambió su disponibilidad a no disponible tras responder y Andrea intenta contratarlo. | El servicio no se confirma, se informa que Jorge no está disponible y se muestra la lista con Luis y Marco. |
| **FA-04:** Con el servicio de SOL-0217 ya confirmado con Jorge, Andrea intenta contratar a Luis Mora Solano. | El sistema lo impide, informa que ya hay un prestador contratado y el servicio sigue con Jorge. |

---

**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-10-25
