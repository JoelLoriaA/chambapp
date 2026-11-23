# Resultados de pruebas

Ejecución de los escenarios de cada caso de uso implementado contra el sistema
levantado con [ambiente-de-desarrollo.md](../06-configuracion/ambiente-de-desarrollo.md)
(base de datos, backend y frontend). Los escenarios son los de
[04-pruebas](../04-pruebas/); el estado de cada caso de uso está en
[estado-de-implementacion.md](../07-construccion/estado-de-implementacion.md).

## Cómo se probó

- **Navegador:** ejecución manual del escenario en la aplicación integrada, con
  las cuentas de demostración (Andrea Chaves como Cliente, Jorge Brenes como
  Prestador y la cuenta del Administrador). La evidencia es una captura en
  [evidencias/](evidencias/).
- **API:** llamada directa al backend levantado (curl o PowerShell), para los
  casos que la interfaz no permite provocar.
- **Unitaria:** prueba JUnit 5 + Mockito sobre el *handler*, en
  `backend/src/test`. Complementa la ejecución en navegador; no la sustituye.
- **Base desde cero:** `docker compose down -v`, `docker compose up -d` y
  `bootRun`, con todos los *changesets* aplicados en orden.

Resultado: **Pasa**, **Falla**, **Pasa con hallazgo** (pasa, pero la prueba
encontró un defecto que se corrigió o se registró), **Diferido** (el escenario
depende de un caso de uso o requerimiento fuera del núcleo construido) o
**No ejecutado**.

## Resumen

| CU | Escenarios | Pasa | Diferido | No ejecutado | Falla |
| --- | --- | --- | --- | --- | --- |
| [CU-01](#cu-01-publicar-solicitud-de-servicio) | 17 | 14 | 3 | 0 | 0 |
| [CU-04](#cu-04-contratar-prestador) | 5 | 5 | 0 | 0 | 0 |
| [CU-05](#cu-05-seguir-estado-del-servicio) | 7 | 4 | 3 | 0 | 0 |
| [CU-09](#cu-09-iniciar-sesión) | 9 | 9 | 0 | 0 | 0 |
| [CU-11](#cu-11-mantener-categorías-de-servicio) | 11 | 9 | 2 | 0 | 0 |
| [CU-02](#cu-02-registrar-perfil-de-prestador) | 5 | 4 | 1 | 0 | 0 |
| [CU-03](#cu-03-responder-a-solicitud-disponible) | 7 | 6 | 1 | 0 | 0 |
| [CU-08](#cu-08-registrar-cuenta-de-cliente) | 5 | 5 | 0 | 0 | 0 |
| [CU-10](#cu-10-verificar-prestador) | 10 | 10 | 0 | 0 | 0 |
| [Base desde cero](#pruebas-de-integración-con-la-base-desde-cero) | 5 | 3 | 0 | 0 | 2 |

## CU-01 Publicar solicitud de servicio

Escenarios: [CU-01-publicar-solicitud-de-servicio.feature](../04-pruebas/CU-01-publicar-solicitud-de-servicio.feature).
Fecha: 21 y 22 de noviembre de 2026.

| Escenario | Cómo | Resultado | Evidencia y observaciones |
| --- | --- | --- | --- |
| Flujo Principal (pago con tarjeta) | | Diferido | Depende del pago con tarjeta (CU-16). El núcleo publica con pago en efectivo, que cubre FA-04. |
| FA-01a Falta la categoría | Navegador, unitaria | Pasa | [01](evidencias/cu-01/01-validacion-campos-vacios.png): los errores se muestran bajo cada campo sin llamar al backend. |
| FA-01b Falta la ubicación | Navegador, unitaria | Pasa | [01](evidencias/cu-01/01-validacion-campos-vacios.png) |
| FA-01c Falta el método de pago | | Diferido | El único método construido es efectivo y queda preseleccionado (CU-16). |
| FA-01d Falta la descripción | Navegador, unitaria | Pasa | [01](evidencias/cu-01/01-validacion-campos-vacios.png) |
| FA-01e Falta el detalle de la dirección | Navegador, unitaria | Pasa | [01](evidencias/cu-01/01-validacion-campos-vacios.png) |
| FA-01f El cantón no pertenece al catálogo | Unitaria | Pasa | `unknownCantonIsRejected`. La interfaz solo ofrece cantones del catálogo, así que no se puede provocar desde el navegador. |
| FA-01g Un texto excede su límite | Unitaria | Pasa | `addressDetailIsLimitedToTwoHundredCharacters`, `descriptionIsLimitedToFiveHundredCharacters`. |
| FA-01h Un texto de exactamente el máximo es válido | Unitaria | Pasa | Mismas pruebas, con el caso del límite exacto. |
| FA-02 Cambia la categoría después de ver la tarifa | Navegador | Pasa | [19](evidencias/cu-01/19-fa02-categoria-inicial.png), [20](evidencias/cu-01/20-fa02-categoria-cambiada.png): al cambiar de "Reparación de urgencia" a "Limpieza de tanque séptico" el rango pasa de ₡20 000 a ₡45 000 a ₡60 000 a ₡120 000 y el formulario sigue disponible. Se usaron estas categorías porque "Flete" quedó inactiva en la prueba del CU-11 FA-02. |
| FA-03 Cancela la publicación antes de confirmarla | Navegador | Pasa | [09](evidencias/cu-01/09-cancelar-formulario-vuelve-inicio.png): vuelve al inicio y no se registra ninguna solicitud. |
| FA-04 Publica con pago en efectivo | Navegador | Pasa | [02](evidencias/cu-01/02-formulario-lleno.png), [03](evidencias/cu-01/03-solicitud-publicada-sol-0002.png), [14](evidencias/cu-01/14-integracion-publicada.png), [15](evidencias/cu-01/15-integracion-lista-pendiente.png); con la base desde cero, [05](evidencias/cu-01/05-publicada-tras-reset-sol-0002.png). |
| FA-05 La reserva es rechazada | | Diferido | Depende del pago con tarjeta (CU-16) y del procesador de pagos (brecha 4). |
| FA-06a Cancela una solicitud pendiente | Navegador, unitaria | Pasa | [06](evidencias/cu-01/06-lista-pendiente.png), [07](evidencias/cu-01/07-confirmacion-cancelar.png), [08](evidencias/cu-01/08-lista-cancelada.png); integrada: [16](evidencias/cu-01/16-integracion-confirmar-cancelar.png), [17](evidencias/cu-01/17-integracion-cancelada.png). |
| FA-06b Cancela una solicitud que no está pendiente | Unitaria | Pasa | `alreadyCancelledRequestIsNotCancellable`. En la interfaz una solicitud cancelada ya no muestra el botón. |
| FA-06c Cancela la solicitud de otra Cliente | Unitaria | Pasa | `anotherClientsRequestIsNotFound`. |
| FA-06d No puede cancelar una solicitud contratada | Navegador | Pasa | [07 del CU-04](evidencias/cu-04/07-mis-solicitudes-contratada.png): la solicitud contratada queda sin acciones. |

Otras verificaciones: una categoría desactivada se rechaza al publicar con el
código 4001 ([10](evidencias/cu-01/10-categoria-desactivada-4001.png)); con la
sesión del Administrador, la ruta del Cliente redirige a `/admin`
([18](evidencias/cu-01/18-integracion-admin-inicio.png)).

Hallazgos:

- [H-01](evidencias/cu-01/hallazgo-01-lista-falla-hired.png): la lista fallaba
  con una solicitud en estado HIRED antes de que el CU-04 estuviera en `main`.
  Se corrigió al integrar el CU-04.
- [H-02](evidencias/cu-01/hallazgo-02-token-cuenta-inexistente.png): un token de
  una cuenta que ya no existe (por ejemplo, después de reiniciar la base) llega
  a la base de datos y falla por la llave foránea en lugar de responder 401.
  Registrado como brecha 10 en [brechas-de-requerimientos.md](../07-construccion/brechas-de-requerimientos.md).

## CU-02 Registrar perfil de prestador

Escenarios: [CU-02-registrar-perfil-de-prestador.feature](../04-pruebas/CU-02-registrar-perfil-de-prestador.feature).
Fecha: 22 y 23 de noviembre de 2026, con la base desde cero. Ejecutados por
Emanuel Araya: 49 casos contra la API, 16 de restricciones del esquema y 13
verificaciones en el navegador (PR #85).

| Escenario | Cómo | Resultado | Evidencia y observaciones |
| --- | --- | --- | --- |
| Flujo Principal Registra su perfil | Navegador, API, unitaria | Pasa | [03](evidencias/cu-02/03-perfil-registrado.png), [04](evidencias/cu-02/04-inicio-perfil-pendiente.png): la cuenta y el perfil se crean en una sola transacción, el perfil queda "Pendiente de verificación" y la cuenta bancaria se muestra con los últimos 4 dígitos. Sin fotografías (brecha 12). |
| FA-01 Falta un dato obligatorio | Navegador, API, unitaria | Pasa | [01](evidencias/cu-02/01-falta-cuenta-bancaria.png): el error aparece bajo el campo. Los formatos de cédula (7001), IBAN (7003), contraseña (1004), teléfono (1005) y correo (1006) se probaron por API y con pruebas unitarias. |
| FA-02 La identificación ya está registrada | Navegador, API, unitaria | Pasa | [02](evidencias/cu-02/02-cedula-ya-registrada.png): código 7002 y conserva lo escrito. El correo y el teléfono repetidos responden 2003 y 2004. |
| FA-03 Falta la fotografía de perfil | | Diferido | Las fotografías no se construyeron (brecha 12). |
| FA-04 Abandona el registro | Navegador | Pasa | Volver al inicio de sesión no crea la cuenta. |

Otras verificaciones: los tres estados del perfil al iniciar sesión, pendiente
([05](evidencias/cu-02/05-otro-prestador-pendiente.png)), activo con acceso a
las solicitudes ([06](evidencias/cu-02/06-perfil-activo-con-solicitudes.png)) y
rechazado con el motivo ([07](evidencias/cu-02/07-perfil-rechazado-con-motivo.png));
una categoría inactiva o inexistente responde 4001; si falla un paso, no queda
una cuenta a medias.

## CU-03 Responder a solicitud disponible

Escenarios: [CU-03-responder-a-solicitud-disponible.feature](../04-pruebas/CU-03-responder-a-solicitud-disponible.feature).
Fecha: 22 de noviembre de 2026, con la base desde cero. Ejecutados por Emanuel
Araya: 34 casos contra la API, 13 verificaciones en el navegador y las
restricciones de la tabla `service_request_dismissals` (PR #77).

| Escenario | Cómo | Resultado | Evidencia y observaciones |
| --- | --- | --- | --- |
| Flujo Principal Responde con su tarifa | Navegador, API, unitaria | Pasa | [01](evidencias/cu-03/01-lista-disponibles.png), [03](evidencias/cu-03/03-respuesta-enviada.png): la lista muestra solo las solicitudes pendientes de la categoría y los cantones de Jorge, no respondidas ni descartadas, y el detalle no muestra la dirección exacta (RS-02). La regla de coincidencia la aplica el CU-02 (brecha 6, cubierta en el PR #85, probada con un prestador pendiente y uno activo). |
| FA-01 Descarta la solicitud | Navegador, API, unitaria | Pasa | [04](evidencias/cu-03/04-solicitud-descartada.png): la solicitud deja de aparecer y el descarte es definitivo (6001 al intentar responderla). |
| FA-02 La solicitud ya no está disponible | API, unitaria | Pasa | Con una solicitud cancelada responde que ya no está disponible. |
| FA-03 Falta la tarifa propuesta | Navegador, API, unitaria | Pasa | Código 1002. |
| FA-04 Ya respondió a la solicitud | API, unitaria | Pasa | Código del CU-03 para respuesta repetida; "ya respondió" tiene prioridad sobre "no pendiente". |
| FA-05 Tarifa fuera de rango | Navegador, API, unitaria | Pasa | [02](evidencias/cu-03/02-tarifa-fuera-de-rango.png): código 6003 con el rango de la solicitud. |
| Saldo pendiente mayor a ₡30 000 | | Diferido | Depende de CU-17 (brecha 7). |

Otras verificaciones: sin sesión, 401; con la sesión de una Cliente, 403.

## CU-04 Contratar prestador

Escenarios: [CU-04-contratar-prestador.feature](../04-pruebas/CU-04-contratar-prestador.feature).
Fecha: 21 y 22 de noviembre de 2026, repetida después de integrar con `main`
y con la base desde cero.

| Escenario | Cómo | Resultado | Evidencia y observaciones |
| --- | --- | --- | --- |
| Flujo Principal | Navegador, unitaria | Pasa | [03](evidencias/cu-04/03-respuestas-prestadores.png), [04](evidencias/cu-04/04-resumen-contratacion.png), [05](evidencias/cu-04/05-mis-servicios-confirmado.png), [06](evidencias/cu-04/06-prestador-servicio-contratado.png); integrada: [09](evidencias/cu-04/09-integracion-cliente-mis-servicios.png), [10](evidencias/cu-04/10-integracion-prestador-servicios.png). La fotografía y la calificación no se muestran (CU-02 y CU-06); el contacto es el correo, no el teléfono. |
| FA-01 No confirma la contratación | Navegador | Pasa | Desde el resumen, volver deja la solicitud "Pendiente" con las respuestas intactas ([02](evidencias/cu-04/02-mis-solicitudes-pendiente.png), [03](evidencias/cu-04/03-respuestas-prestadores.png)). |
| FA-02 Ningún prestador ha respondido | Navegador | Pasa | [12](evidencias/cu-04/12-fa02-solicitud-publicada.png), [13](evidencias/cu-04/13-fa02-sin-respuestas.png): la solicitud SOL-0003 recién publicada muestra "Aún no hay prestadores que hayan respondido" y sigue "Pendiente". |
| FA-03 El prestador ya no está disponible | Unitaria | Pasa (provisional) | `discardedReplyIsNotAvailable`, `acceptedReplyIsNotAvailable`, `replyOfAnotherRequestIsNotAvailable`. Cobertura provisional de la brecha 5: la disponibilidad horaria llega con CU-14. |
| FA-04 Intenta contratar a un segundo prestador | Navegador, unitaria | Pasa | [08](evidencias/cu-04/08-reintento-url-bloqueado.png): volver a contratar por URL informa que la solicitud ya no admite contratación; `alreadyHiredRequestIsRejectedAndKeepsTheFirstProvider`. |

Hallazgo [H-01](evidencias/cu-04/hallazgo-01-client-sin-enlaces.png): `/client`
no tenía enlaces a las pantallas del Cliente. Se resuelve con los menús por rol
de la pasada de estilo.

## CU-05 Seguir estado del servicio

Escenarios: [CU-05-seguir-estado-del-servicio.feature](../04-pruebas/CU-05-seguir-estado-del-servicio.feature).
Fecha: 22 de noviembre de 2026, con la base desde cero (15 *changesets*,
[09-base-desde-cero.txt](evidencias/cu-05/09-base-desde-cero.txt)).

| Escenario | Cómo | Resultado | Evidencia y observaciones |
| --- | --- | --- | --- |
| Flujo Principal (1 de 3) "En camino" | Navegador, unitaria | Pasa | [01](evidencias/cu-05/01-cliente-seguimiento-confirmado.png), [02](evidencias/cu-05/02-prestador-seguimiento-confirmado.png), [03](evidencias/cu-05/03-prestador-en-camino.png), [04](evidencias/cu-05/04-cliente-aviso-en-camino.png): la Cliente ve el aviso en menos de 5 segundos. |
| Flujo Principal (2 de 3) "En ejecución" | Navegador, unitaria | Pasa | [05](evidencias/cu-05/05-prestador-en-ejecucion.png) |
| Flujo Principal (3 de 3) "Completado" con efectivo | Navegador, unitaria | Pasa | [07](evidencias/cu-05/07-cliente-completado-calificar-deshabilitado.png); el historial tiene tres filas con Jorge como autor ([08](evidencias/cu-05/08-historial-estados.txt)) y el evento de servicio completado se publica. |
| Flujo Principal (3 de 3, con tarjeta) | | Diferido | CU-16. |
| Flujo Principal (3 de 3, comisión) | | Diferido | CU-16 y RF-14. El evento ya se publica para que lo consuman. |
| Flujo Principal (3 de 3, comprobante) | | Diferido | CU-13. |
| FA-01 Estado fuera de secuencia | Navegador, API, unitaria | Pasa con hallazgo | [06](evidencias/cu-05/06-prestador-error-ya-completado.png): desde una ventana desactualizada se rechaza con 4012 y no se registra en el historial. El 4010 desde "Confirmado" lo cubre la prueba de punta a punta del backend. |

Otras verificaciones: "Cancelar servicio" lleva a la pantalla provisional del
CU-15 ([10](evidencias/cu-05/10-cancelar-servicio-provisional.png),
[11](evidencias/cu-05/11-volver-al-seguimiento.png)).

Hallazgo [H-01](evidencias/cu-05/hallazgo-01-error-4011-con-datos-viejos.png):
con un servicio inexistente (4011) la pantalla mostraba los datos anteriores y
seguía consultando. Se corrigió y se volvió a probar
([12](evidencias/cu-05/12-hallazgo-01-corregido.png)).

## CU-08 Registrar cuenta de cliente

Escenarios: [CU-08-registrar-cuenta-de-cliente.feature](../04-pruebas/CU-08-registrar-cuenta-de-cliente.feature).
Fecha: 22 de noviembre de 2026, con la base desde cero. Ejecutados por Paolo
Arellano en `http://localhost:5173/register` (PR #75).

| Escenario | Cómo | Resultado | Evidencia y observaciones |
| --- | --- | --- | --- |
| Flujo Principal Registra su cuenta | Navegador, unitaria | Pasa | La cuenta queda creada con la contraseña cifrada con BCrypt. Probado en el navegador por Paolo Arellano, sin capturas. |
| FA-01 Falta el teléfono | Navegador, unitaria | Pasa | Se valida en el formulario y en el backend (1002). |
| FA-02 Contraseña sin el formato | Navegador, unitaria | Pasa | Longitud, letra y número (1004). |
| FA-03 Correo de otra cuenta | Navegador, unitaria | Pasa | Código 2003, con la opción de ir a iniciar sesión. El teléfono repetido se rechaza igual (2004, `phoneAlreadyInUseIsRejected`). |
| FA-04 Cancela el registro | Navegador | Pasa | Vuelve a `/login` sin crear la cuenta. |

## CU-09 Iniciar sesión

Escenarios: [CU-09-iniciar-sesion.feature](../04-pruebas/CU-09-iniciar-sesion.feature).
Fecha: 21 a 23 de noviembre de 2026. Navegador: Emanuel Araya.

| Escenario | Cómo | Resultado | Evidencia y observaciones |
| --- | --- | --- | --- |
| Flujo Principal | Navegador, unitaria | Pasa | Se ejecuta al inicio de cada prueba de los demás casos de uso, con las tres cuentas de demostración; `validCredentialsReturnTokenAndResetFailedAttempts`. |
| FA-01 Contraseña incorrecta | Navegador, unitaria | Pasa | [01](evidencias/cu-09/01-contrasena-incorrecta.png): "Correo electrónico o contraseña incorrectos", sin indicar cuál; `wrongPasswordReturnsInvalidCredentialsAndCountsTheAttempt`. |
| FA-01 Correo sin cuenta | Navegador, unitaria | Pasa | [02](evidencias/cu-09/02-correo-sin-cuenta.png): el mismo mensaje que con la contraseña incorrecta; `unknownEmailReturnsInvalidCredentialsWithoutCheckingPassword`. |
| FA-02 Bloqueo en el quinto intento | Navegador, unitaria | Pasa | [03](evidencias/cu-09/03-bloqueo-quinto-intento.png): al quinto intento fallido la cuenta queda bloqueada 15 minutos; `failedAttemptLocksAccountOnlyOnFifthConsecutiveFailure`. |
| FA-03 Intento con la cuenta bloqueada | Navegador, unitaria | Pasa | [04](evidencias/cu-09/04-cuenta-bloqueada.png): informa los minutos que faltan sin revisar la contraseña; `attemptWhileLockedReturnsRemainingMinutesWithoutCheckingPassword`. |
| FA-03 Después de terminado el bloqueo | Unitaria | Pasa | `validCredentialsAfterLockExpiresReturnToken`. No se esperó los 15 minutos en el navegador. |
| FA-03 El contador se reinicia | Unitaria | Pasa | `failedAttemptAfterLockExpiresStartsANewCount`. |
| FA-04 Prestador pendiente de verificación | Navegador | Pasa | Con el CU-02: [04 del CU-02](evidencias/cu-02/04-inicio-perfil-pendiente.png). Inicia sesión, ve que su perfil está pendiente y no ve solicitudes. |
| FA-04 Prestador rechazado | Navegador | Pasa | [07 del CU-02](evidencias/cu-02/07-perfil-rechazado-con-motivo.png): ve el motivo del rechazo y no ve solicitudes. El rechazo se registró directamente en la base, porque el CU-10 todavía no estaba en `main`. |

## CU-10 Verificar prestador

Escenarios: [CU-10-verificar-prestador.feature](../04-pruebas/CU-10-verificar-prestador.feature).
Fecha: 23 de noviembre de 2026, con la base desde cero. Backend de Paolo
Arellano (PR #86); pantallas y pruebas en el navegador de Joel Loría
(PR #93). Los datos de los prestadores son ficticios.

| Escenario | Cómo | Resultado | Evidencia y observaciones |
| --- | --- | --- | --- |
| Flujo Principal Aprueba un perfil | Navegador, unitaria | Pasa | [01](evidencias/cu-10/01-registro-mario.png) y [02](evidencias/cu-10/02-registro-daniela.png): Mario Solís Vega y Daniela Rojas Brenes se registran con datos ficticios. [03](evidencias/cu-10/03-lista-pendientes.png): la lista muestra primero a Mario, el registro más antiguo. [04](evidencias/cu-10/04-detalle-mario.png): el detalle muestra los datos declarados y "Pendiente de verificación", sin la cuenta bancaria. [09](evidencias/cu-10/09-confirmar-aprobacion.png): se confirma la aprobación. [11](evidencias/cu-10/11-mario-perfil-activo.png): Mario inicia sesión y ve "Su perfil está activo" (brecha 14). Sin fotografías: se revisan los datos declarados (brecha 12). |
| FA-01 Rechaza un perfil con motivo | Navegador, unitaria | Pasa | [07](evidencias/cu-10/07-motivo-escrito.png) y [08](evidencias/cu-10/08-rechazo-registrado.png): con el motivo "El número de identificación no corresponde al nombre declarado", aparece la notificación y Daniela sale de la lista. |
| FA-02 Rechaza sin motivo | Navegador, unitaria | Pasa | [06](evidencias/cu-10/06-rechazo-sin-motivo.png): código 1002, "Faltan campos obligatorios"; el perfil sigue pendiente. Observación: el mensaje queda visible mientras se escribe el motivo, hasta el siguiente envío. |
| FA-02 Rechaza con un motivo de solo espacios | Unitaria | Pasa | `spacesOnlyReasonIsRejected` y `emptyReasonIsRejected`: un motivo vacío o de solo espacios responde 1002; `reasonIsTrimmedBeforeItIsSaved` comprueba que el motivo válido se guarda recortado. |
| Motivo de más de 500 caracteres | Navegador, unitaria | Pasa | [05](evidencias/cu-10/05-formulario-rechazo.png): el campo muestra el contador 0/500 y no deja escribir más. `reasonAboveFiveHundredCharactersIsRejected`: el backend responde 8002; `reasonOfExactlyFiveHundredCharactersIsAccepted` acepta el límite exacto. |
| FA-03 No hay perfiles pendientes | Navegador, API | Pasa | [10](evidencias/cu-10/10-sin-pendientes.png): "No hay perfiles pendientes de verificación." Por API, con la base desde cero, la lista responde vacía. |
| FA-04 Sale del perfil sin decidir | Navegador | Pasa | "Volver a los perfiles pendientes" ([04](evidencias/cu-10/04-detalle-mario.png)) regresa a la lista y el perfil sigue pendiente. |
| Otra Administradora ya decidió | Unitaria | Pasa | `alreadyActiveProfileIsNotApprovedAgain`, `alreadyRejectedProfileIsNotApproved`, `alreadyActiveProfileIsNotRejected` y `alreadyRejectedProfileIsNotRejectedAgain`: código 8001. La decisión bloquea la fila con `findWithLockById` antes de revisar el estado. Observación: si otro Administrador decide primero, el detalle sigue mostrando "Pendiente" con el mensaje de error hasta recargar. |
| El perfil no existe | Unitaria | Pasa | `unknownProfileIsNotFound`: código 7004. |
| Un Cliente no puede verificar prestadores | API | Pasa | Con la sesión de Andrea Chaves (Cliente), la lista responde 403; con la de un Prestador de Servicio, también 403; sin sesión, 401. De paso se comprobó el bloqueo del CU-09: después de 5 contraseñas equivocadas, la cuenta de Andrea quedó bloqueada (2002) hasta reiniciar el contador. |

## CU-11 Mantener categorías de servicio

Escenarios: [CU-11-mantener-categorias-de-servicio.feature](../04-pruebas/CU-11-mantener-categorias-de-servicio.feature).
Fecha: 21 y 22 de noviembre de 2026.

| Escenario | Cómo | Resultado | Evidencia y observaciones |
| --- | --- | --- | --- |
| Flujo Principal Crea una categoría | Navegador, unitaria | Pasa | [01](evidencias/cu-11/01-lista-inicial.png), [06](evidencias/cu-11/06-categoria-creada.png): aparece sin recargar, ordenada por nombre. |
| FA-01 Modifica la tarifa máxima | | Diferido | Modificar queda fuera del núcleo ([brecha 9](../07-construccion/brechas-de-requerimientos.md)). |
| FA-02 Desactiva una categoría con solicitudes | Navegador, unitaria | Pasa | [09](evidencias/cu-11/09-fa02-solicitud-pendiente-flete.png) a [12](evidencias/cu-11/12-fa02-flete-inactiva.png), [15](evidencias/cu-11/15-fa02-flete-no-se-ofrece.png), [16](evidencias/cu-11/16-fa02-solicitud-conserva-flete.png): la confirmación indica una solicitud pendiente, la categoría deja de ofrecerse y la solicitud la conserva. La categoría ya inactiva (3008) no se reproduce en la interfaz porque la lista se refresca al recuperar el foco; la cubre la prueba unitaria. |
| FA-03a Máxima menor que mínima | Navegador, unitaria | Pasa | [04](evidencias/cu-11/04-maxima-menor-que-minima.png) |
| FA-03b Tarifa mínima ₡0 | Navegador, unitaria | Pasa | [03](evidencias/cu-11/03-tarifa-minima-cero.png) |
| FA-03c Comisión mayor que 100 % | Navegador, unitaria | Pasa | [05](evidencias/cu-11/05-nombre-decimales-comision.png) |
| FA-03d Falta la tarifa máxima | Navegador, unitaria | Pasa | [02](evidencias/cu-11/02-campos-vacios-sin-post.png): sin solicitud POST en la pestaña Network. |
| FA-03e Nombre de más de 80 caracteres | Navegador, unitaria | Pasa | [05](evidencias/cu-11/05-nombre-decimales-comision.png) |
| FA-03f Tarifa con más de 2 decimales | Navegador, unitaria | Pasa | [05](evidencias/cu-11/05-nombre-decimales-comision.png) |
| FA-04 Nombre de otra categoría | Navegador, unitaria | Pasa | [07](evidencias/cu-11/07-nombre-repetido.png): conserva lo escrito. |
| FA-05 Cancela una modificación | Navegador | Diferido (parcial) | La cancelación de la desactivación pasa ([13](evidencias/cu-11/13-fa05-confirmacion-antes-de-cancelar.png), [14](evidencias/cu-11/14-fa05-sigue-activa-tras-cancelar.png)); la de una modificación espera FA-01. |

Otra verificación: sin token la API responde 401
([08](evidencias/cu-11/08-api-sin-token-401.png)).

## Pruebas de integración con la base desde cero

Antes de fusionar cada caso de uso se levantó el sistema con la base vacía
(`docker compose down -v`, `docker compose up -d` y `bootRun`), porque
`./gradlew build` compila y pasa las pruebas aunque el changelog de Liquibase
esté roto.

| Fecha | Estado de `main` | Resultado | Evidencia y observaciones |
| --- | --- | --- | --- |
| 22 nov, 11:46 a. m. | CU-01, CU-04, CU-05, CU-09 y CU-11 | Pasa | 15 *changesets* aplicados ([09-base-desde-cero.txt](evidencias/cu-05/09-base-desde-cero.txt)). |
| 22 nov, 10:00 p. m. | Después del CU-08 (#75) | **Falla** | Liquibase no arrancaba: al resolver el conflicto del #75, el *changeset* 018-02 quedó sin su `</changeSet>` y el 013-01 quedó anidado, así que el XML era inválido. Lo detectó Emanuel al probar el CU-02. |
| 22 nov, 10:24 p. m. | Con la corrección del #84 | Pasa | Los 18 *changesets* corren en orden y el backend arranca. Después, con el CU-02 (#85), son 20. |
| 23 nov, 12:05 p. m. | Rama del CU-10 (#86), antes de fusionar | **Falla** | Liquibase aplicó los 21 *changesets*, pero el backend no arrancaba: la consulta del detalle del CU-10 tenía el mismo nombre de clase que una del CU-02 (`GetProviderProfileQueryImpl`) y Spring les asignaba el mismo nombre de componente. Las 277 pruebas unitarias pasaban porque no levantan Spring. Lo detectó Joel Loría al probar el PR. |
| 23 nov, 12:08 p. m. | Con la corrección en la misma rama del #86 | Pasa | Se renombró la consulta del CU-10 a `GetProviderProfileReviewQuery`. Los 21 *changesets* corren en orden, el backend arranca y la lista de perfiles pendientes responde con la sesión del Administrador. |

## Pruebas automáticas

`./gradlew build` ejecuta Checkstyle, las pruebas de estructura (ArchUnit) y
las pruebas unitarias de los *handlers*. Resultado al cierre, el 23 de
noviembre de 2026 a la 1:19 p. m., con todo `main` integrado (CU-01 a CU-05,
CU-08 a CU-11, la pasada de estilo y el mapa):

| Clases de prueba | Pruebas | Fallos | Errores | Omitidas | Checkstyle y ArchUnit |
| --- | --- | --- | --- | --- | --- |
| 28 | 277 | 0 | 0 | 0 | Sin errores |

Al iniciar el cierre (antes del CU-10) eran 24 clases y 257 pruebas; el CU-10
agregó 4 clases y 20 pruebas. En el frontend, `npm run lint` termina sin
errores ni advertencias y `npm run build` compila sin errores, con una
advertencia de Vite por tamaño: el fragmento del mapa (`MapLibreView`, 1,08 MB;
297 kB comprimido) supera los 500 kB. Ese fragmento se carga con `lazy()` solo
en el detalle de una solicitud disponible; el resto de la aplicación es un
fragmento de 424 kB (131 kB comprimido).
