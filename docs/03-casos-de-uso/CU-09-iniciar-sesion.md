# Caso de Uso

## Título del Caso de Uso
CU-09 — Iniciar sesión

## Descripción
Permite que un Cliente, un Prestador de Servicio o un Administrador de la Plataforma inicie sesión con el correo electrónico y la contraseña de su cuenta. A partir de ese momento, las acciones que realice quedan atribuidas a su cuenta y solo tiene acceso a las funciones de su rol.

En este documento, **el usuario** designa a cualquiera de los tres actores primarios, porque los tres siguen exactamente el mismo flujo.

Atiende el requerimiento funcional [RF-10](../02-requerimientos/funcionales/RF-10-iniciar-sesion.md) (Iniciar sesión, Problema 1).

Issue de construcción: [#19](https://github.com/JoelLoriaA/chambapp-if6100/issues/19).

## Actores
- **Primarios**: Cliente, Prestador de Servicio, Administrador de la Plataforma
- **Secundarios**: Ninguno

## Precondiciones
- El usuario tiene una cuenta registrada (CU-08 para el Cliente, CU-02 para el Prestador de Servicio; la cuenta del Administrador de la Plataforma existe desde la puesta en marcha del sistema).
- El usuario no tiene una sesión iniciada.

## Postcondiciones
**Éxito (flujo principal y FA-04):**
- La sesión queda iniciada y asociada a la cuenta del usuario.
- El usuario solo tiene acceso a las funciones de su rol.
- El contador de intentos fallidos de la cuenta vuelve a cero.

**Falla (FA-01 a FA-03):**
- No se inicia ninguna sesión.
- Después de 5 intentos fallidos consecutivos, la cuenta queda bloqueada durante 15 minutos.
- Al expirar el bloqueo de 15 minutos, el contador de intentos fallidos vuelve a cero.

## Flujo Principal
1. El **usuario** selecciona la opción de iniciar sesión.
2. El sistema solicita el correo electrónico y la contraseña.
3. El **usuario** indica su correo electrónico y su contraseña.
4. El **usuario** confirma el inicio de sesión.
5. El sistema verifica que el correo electrónico pertenezca a una cuenta registrada, que la cuenta no esté bloqueada y que la contraseña coincida con la de esa cuenta.
6. El sistema inicia la sesión, reinicia el contador de intentos fallidos y muestra al **usuario** las funciones de su rol.

## Flujos Alternativos
### FA-01: Correo electrónico o contraseña incorrectos
1. El sistema detecta en el paso 5 del flujo principal que el correo electrónico no pertenece a ninguna cuenta o que la contraseña no coincide.
2. El sistema no inicia la sesión, registra el intento fallido e informa que el correo electrónico o la contraseña son incorrectos, sin indicar cuál de los dos.
3. El caso de uso continúa en el paso 3 del flujo principal.

### FA-02: Quinto intento fallido consecutivo
1. El sistema registra en el paso 2 de FA-01 el quinto intento fallido consecutivo sobre la misma cuenta.
2. El sistema bloquea la cuenta durante 15 minutos e informa al **usuario** que la cuenta está bloqueada y el tiempo que falta para el desbloqueo.
3. El caso de uso termina.

### FA-03: La cuenta está bloqueada
1. El sistema detecta en el paso 5 del flujo principal que la cuenta está bloqueada.
2. El sistema no inicia la sesión, aunque la contraseña sea correcta, e informa el tiempo que falta para el desbloqueo.
3. El caso de uso termina.

> **Regla:** Al expirar el bloqueo de 15 minutos, el contador de intentos fallidos vuelve a cero. El siguiente intento fallido comenzará una nueva secuencia desde 1.

### FA-04: El perfil del Prestador de Servicio no está activo
1. El sistema detecta en el paso 6 del flujo principal que el usuario es un **Prestador de Servicio** con perfil en estado "Pendiente de verificación" o "Rechazado".
2. El sistema inicia la sesión y muestra el estado del perfil, junto con el motivo del rechazo cuando el perfil fue rechazado (CU-10).
3. El sistema no muestra solicitudes disponibles al **Prestador de Servicio** mientras su perfil no esté en estado "Activo".
4. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-09.png)

## Requerimientos Especiales
- El sistema rechaza el inicio de sesión sin indicar cuál de los dos datos es incorrecto (criterio de aceptación de RF-10).
- Después de iniciar sesión, las solicitudes, respuestas y calificaciones que el usuario registre quedan asociadas a su cuenta (criterio de aceptación de RF-10).
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), puntos 1 y 2: toda función distinta del registro y del inicio de sesión exige una sesión iniciada, y cada función está disponible solo para su rol.
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), punto 4: después de 5 intentos fallidos consecutivos, la cuenta queda bloqueada durante 15 minutos.
- La sesión dura 5 horas desde que se inicia. Al vencer, la siguiente acción lleva al usuario a iniciar sesión de nuevo. La duración es un parámetro de configuración (`JWT_EXPIRATION`, en milisegundos; ver [ambiente-de-desarrollo.md](../06-configuracion/ambiente-de-desarrollo.md)).
- La recuperación de contraseña queda fuera del alcance de este entregable.

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-09-iniciar-sesion.feature`](../04-pruebas/CU-09-iniciar-sesion.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Andrea Chaves Rojas, Cliente, indica andrea.chaves@correo.cr y "Chamba2026". | Se inicia la sesión y Andrea ve las funciones del Cliente, sin acceso a las del Administrador de la Plataforma. |
| **FA-01:** Andrea indica andrea.chaves@correo.cr y "Chamba2025". | No se inicia la sesión y se informa que el correo o la contraseña son incorrectos, sin decir cuál. |
| **FA-02:** Andrea acumula su quinto intento fallido consecutivo a las 9:00 a. m. | La cuenta queda bloqueada hasta las 9:15 a. m. y se informa el tiempo restante. |
| **FA-03:** A las 9:05 a. m., con la cuenta bloqueada, Andrea indica la contraseña correcta. | No se inicia la sesión y se informa que faltan 10 minutos para el desbloqueo. |
| **FA-04:** Mario Solís Vega, Prestador de Servicio con perfil "Pendiente de verificación", inicia sesión con datos correctos. | Se inicia la sesión, Mario ve que su perfil está pendiente de verificación y no ve solicitudes disponibles. |

---

**Documento Preparado Por:** Jorge Paolo Arellano Maroto  
**Fecha:** 2026-10-19
