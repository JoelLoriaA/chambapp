# Caso de Uso

## Título del Caso de Uso
CU-10 — Verificar prestador

## Descripción
Permite al Administrador de la Plataforma revisar los perfiles de Prestador de Servicio que están pendientes de verificación, comparar los datos de identidad indicados con la fotografía del documento de identidad y con la fotografía de perfil, y aprobar o rechazar cada perfil. Solo un perfil aprobado queda activo y empieza a recibir solicitudes (CU-03).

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
- El Prestador de Servicio fue notificado de la aprobación.
- El Prestador de Servicio empieza a recibir las solicitudes de su categoría y su zona de cobertura (CU-03).

**Rechazo (FA-01):**
- El perfil revisado queda en estado "Rechazado" con el motivo indicado.
- El Prestador de Servicio fue notificado del rechazo y de su motivo.
- El Prestador de Servicio no recibe solicitudes.

**Sin decisión (FA-03 y FA-04):**
- Los perfiles conservan el estado "Pendiente de verificación".

## Flujo Principal
1. El **Administrador de la Plataforma** selecciona la opción de verificar prestadores.
2. El sistema muestra la lista de perfiles en estado "Pendiente de verificación", ordenada del registro más antiguo al más reciente.
3. El **Administrador de la Plataforma** selecciona un perfil de la lista.
4. El sistema muestra el nombre completo, el número de identificación, la fotografía del documento de identidad y la fotografía de perfil del **Prestador de Servicio**.
5. El **Administrador de la Plataforma** compara el nombre y el número de identificación con los que aparecen en la fotografía del documento, y la fotografía de perfil con la del documento.
6. El **Administrador de la Plataforma** aprueba el perfil.
7. El sistema cambia el estado del perfil a "Activo" y notifica la aprobación al **Prestador de Servicio**.
8. El sistema retira el perfil de la lista de pendientes.

## Flujos Alternativos
### FA-01: El Administrador de la Plataforma rechaza el perfil
1. El **Administrador de la Plataforma** rechaza el perfil en lugar de aprobarlo (paso 6 del flujo principal).
2. El sistema solicita el motivo del rechazo.
3. El **Administrador de la Plataforma** indica el motivo y confirma el rechazo.
4. El sistema cambia el estado del perfil a "Rechazado", guarda el motivo y notifica al **Prestador de Servicio** el rechazo junto con el motivo.
5. El caso de uso continúa en el paso 8 del flujo principal.

### FA-02: Rechazo sin motivo
1. El **Administrador de la Plataforma** confirma el rechazo sin haber indicado el motivo (paso 3 de FA-01).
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
- El sistema solo permite aprobar o rechazar perfiles en estado "Pendiente de verificación" (criterio de aceptación de RF-11).
- El rechazo exige un motivo, y el sistema notifica al Prestador de Servicio el resultado, con el motivo cuando es un rechazo (criterios de aceptación de RF-11).
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), punto 2: la verificación de prestadores está disponible solo para el Administrador de la Plataforma.
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), implicaciones: la fotografía del documento de identidad solo la ve el Administrador de la Plataforma.
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), punto 6: el nombre completo y la fotografía de perfil que el Administrador de la Plataforma aprueba son los que el Cliente ve antes de contratar (CU-04).

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-10-verificar-prestador.feature`](../04-pruebas/CU-10-verificar-prestador.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Laura Castro Mora, Administradora, revisa el perfil de Mario Solís Vega (identificación 1-0000-0002), cuyos datos coinciden con el documento, y lo aprueba. | El perfil pasa a "Activo", Mario recibe la notificación de aprobación y sale de la lista de pendientes. |
| **FA-01:** Laura revisa el perfil de Daniela Rojas Brenes, cuya fotografía del documento no es legible, lo rechaza con el motivo "La fotografía del documento de identidad no es legible". | El perfil pasa a "Rechazado" y Daniela recibe la notificación con el motivo. |
| **FA-02:** Laura rechaza el perfil de Daniela sin indicar motivo. | No se registra el rechazo, se informa que el motivo es obligatorio y el perfil sigue pendiente. |
| **FA-03:** Laura abre la verificación de prestadores sin perfiles pendientes. | Se informa que no hay perfiles pendientes de verificación. |
| **FA-04:** Laura abre el perfil de Mario y sale sin decidir. | El perfil sigue en "Pendiente de verificación" y en la lista. |

---

**Documento Preparado Por:** Jorge Paolo Arellano Maroto  
**Fecha:** 2026-10-19
