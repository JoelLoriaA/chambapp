# Caso de Uso

## Título del Caso de Uso
CU-10 — Verificar prestador

## Descripción
Permite al Administrador de la Plataforma revisar los perfiles de Prestador de Servicio que están pendientes de verificación, revisar los datos que el prestador declaró (nombre completo, número de identificación, correo, teléfono, categorías de servicio y cantones de cobertura) y aprobar o rechazar cada perfil. Solo un perfil aprobado queda activo y empieza a recibir solicitudes (CU-03).

> **Cobertura provisional (brecha 12):** el registro del prestador (CU-02) no guarda la fotografía del documento de identidad ni la fotografía de perfil, así que la revisión se hace con los datos declarados y no hay imágenes que comparar. La comparación con el documento se agrega cuando existan las fotografías.

Atiende el requerimiento funcional [RF-11](../02-requerimientos/funcionales/RF-11-verificar-prestador.md) (Verificar prestador, Problema 1).

Issue de construcción: [#20](https://github.com/JoelLoriaA/chambapp-if6100/issues/20).

## Actores
- **Primarios**: Administrador de la Plataforma
- **Secundarios**: Prestador de Servicio (recibe el resultado de la verificación)

## Precondiciones
- El Administrador de la Plataforma tiene una sesión iniciada (CU-09).
- Existe al menos un perfil de Prestador de Servicio en estado "Pendiente de verificación" (CU-02), salvo en el caso descrito en FA-03.

## Postcondiciones
**Éxito (flujo principal):**
- El perfil revisado queda en estado "Activo".
- Quedan registradas la fecha y hora de la decisión y la cuenta del Administrador de la Plataforma que la tomó.
- El Prestador de Servicio ve "Activo" como el estado de su propio perfil (brecha 14: no hay notificación push ni por correo).
- El Prestador de Servicio empieza a recibir las solicitudes de sus categorías y sus cantones de cobertura con la regla de coincidencia de RF-03 que aplica el CU-02 (CU-03).

**Rechazo (FA-01):**
- El perfil revisado queda en estado "Rechazado" con el motivo indicado.
- Quedan registradas la fecha y hora de la decisión y la cuenta del Administrador de la Plataforma que la tomó.
- El Prestador de Servicio ve "Rechazado" y el motivo como el estado de su propio perfil (brecha 14).
- El Prestador de Servicio no recibe solicitudes, porque la regla de coincidencia del CU-02 solo considera perfiles "Activos".

**Sin decisión (FA-03 y FA-04):**
- Los perfiles conservan el estado "Pendiente de verificación".

## Flujo Principal
1. El **Administrador de la Plataforma** selecciona la opción de verificar prestadores.
2. El sistema muestra la lista de perfiles en estado "Pendiente de verificación", ordenada del registro más antiguo al más reciente.
3. El **Administrador de la Plataforma** selecciona un perfil de la lista.
4. El sistema muestra el nombre completo, el número de identificación (con el formato "9-9999-9999"), el correo, el teléfono, las categorías de servicio y los cantones de cobertura del **Prestador de Servicio**, junto con el estado del perfil. No muestra la cuenta bancaria ni la contraseña.
5. El **Administrador de la Plataforma** revisa los datos declarados (cobertura provisional, brecha 12).
6. El **Administrador de la Plataforma** aprueba el perfil.
7. El sistema comprueba que el perfil sigue en "Pendiente de verificación", cambia su estado a "Activo" y registra la fecha, la hora y el Administrador de la Plataforma que decidió. El **Prestador de Servicio** ve el resultado en su propio perfil (brecha 14).
8. El sistema retira el perfil de la lista de pendientes.

## Flujos Alternativos
### FA-01: El Administrador de la Plataforma rechaza el perfil
1. El **Administrador de la Plataforma** rechaza el perfil en lugar de aprobarlo (paso 6 del flujo principal).
2. El sistema solicita el motivo del rechazo.
3. El **Administrador de la Plataforma** indica el motivo y confirma el rechazo.
4. El sistema comprueba que el perfil sigue en "Pendiente de verificación", cambia su estado a "Rechazado", guarda el motivo sin espacios al inicio ni al final y registra la fecha, la hora y el Administrador de la Plataforma que decidió. El **Prestador de Servicio** ve el rechazo y el motivo en su propio perfil (brecha 14).
5. El caso de uso continúa en el paso 8 del flujo principal.

### FA-02: Rechazo sin motivo
1. El **Administrador de la Plataforma** confirma el rechazo sin haber indicado el motivo, o con un motivo que solo tiene espacios (paso 3 de FA-01).
2. El sistema no registra el rechazo e informa que el motivo es obligatorio.
3. El caso de uso continúa en el paso 3 de FA-01.

### FA-03: No hay perfiles pendientes de verificación
1. El sistema no encuentra perfiles en estado "Pendiente de verificación" (paso 2 del flujo principal).
2. El sistema informa al **Administrador de la Plataforma** que no hay perfiles pendientes.
3. El caso de uso termina.

### FA-04: El Administrador de la Plataforma sale sin decidir
1. El **Administrador de la Plataforma** sale del perfil sin aprobarlo ni rechazarlo (entre los pasos 4 y 5 del flujo principal).
2. El sistema conserva el perfil en estado "Pendiente de verificación" y en la lista de pendientes.
3. El caso de uso continúa en el paso 2 del flujo principal.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-10.png)

## Requerimientos Especiales
- El sistema solo permite aprobar o rechazar perfiles en estado "Pendiente de verificación" (criterio de aceptación de RF-11). Si otro Administrador de la Plataforma ya decidió, o el perfil no existe, el sistema lo informa y no cambia nada.
- La decisión es definitiva: no se puede volver un perfil "Activo" o "Rechazado" a "Pendiente de verificación" ni decidirlo de nuevo.
- La regla anterior se comprueba otra vez justo antes de guardar, con el perfil bloqueado mientras se guarda la decisión, para que dos decisiones simultáneas sobre el mismo perfil no se registren las dos.
- El rechazo exige un motivo (criterio de aceptación de RF-11). El motivo se guarda sin espacios al inicio ni al final y tiene como máximo 500 caracteres; un motivo vacío o de solo espacios se trata como FA-02.
- Cada decisión registra la fecha y hora en que se tomó y la cuenta del Administrador de la Plataforma que la tomó.
- El resultado llega al Prestador de Servicio como el estado de su propio perfil ("Activo", o "Rechazado" con el motivo), que ve al iniciar sesión (CU-09, FA-04) o al consultar su perfil (CU-02). No hay notificación push ni por correo (brecha 14, decisión "Diferida").
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), punto 2: la verificación de prestadores está disponible solo para el Administrador de la Plataforma.
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), implicaciones: la fotografía del documento de identidad solo la ve el Administrador de la Plataforma (diferida junto con las fotografías, brecha 12).
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), punto 6: el nombre completo y la fotografía de perfil que el Administrador de la Plataforma aprueba son los que el Cliente ve antes de contratar (CU-04).

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-10-verificar-prestador.feature`](../04-pruebas/CU-10-verificar-prestador.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Laura Castro Mora, Administradora, revisa los datos declarados de Mario Solís Vega (identificación 1-0000-0002, categoría "Flete") y aprueba el perfil. | El perfil pasa a "Activo", sale de la lista de pendientes y Mario ve "Activo" en su perfil. |
| **FA-01:** Laura revisa el perfil de Daniela Rojas Brenes y lo rechaza con el motivo "El número de identificación no corresponde al nombre declarado". | El perfil pasa a "Rechazado" con ese motivo y Daniela lo ve en su perfil. |
| **FA-02:** Laura rechaza el perfil de Daniela sin indicar motivo, o con un motivo de solo espacios. | No se registra el rechazo, se informa que el motivo es obligatorio y el perfil sigue pendiente. |
| **FA-03:** Laura abre la verificación de prestadores sin perfiles pendientes. | Se informa que no hay perfiles pendientes de verificación. |
| **FA-04:** Laura abre el perfil de Mario y sale sin decidir. | El perfil sigue en "Pendiente de verificación" y en la lista. |

---

**Documento Preparado Por:** Jorge Paolo Arellano Maroto  
**Fecha:** 2026-10-19
