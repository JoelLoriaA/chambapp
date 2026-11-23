# Cambios del PC2 al PC3

Registro de cómo se atendió cada observación del resultado del Entregable 2
(PC2). Cada fila indica qué se cambió, en qué archivos y el issue con el que se
le dio seguimiento en el tablero del proyecto. Si una observación no se
atendió, la fila lo dice y explica por qué.

Fuentes:

- Documento de calificación del PC2: una observación sobre el diagrama de
  contexto, cuyo descuento el profesor retiró después (nota final de 100), y los
  comentarios de la defensa oral. La observación se atendió igual.
- Detalle de observaciones por caso de uso (revisión de factibilidad). El
  profesor indicó que son recomendaciones; se atendieron las que impedían que
  el núcleo funcionara y el resto se difirió con justificación.

## 1. Observación prioritaria

| # | Observación del PC2 | Qué se cambió | Archivo(s) | Issue |
| --- | --- | --- | --- | --- |
| 1 | Diagrama de contexto: incluye información que no corresponde a un diagrama de contexto (credenciales y prestador). | Se quitaron los flujos "Credenciales" del Cliente, del Prestador de Servicio y del Administrador de la Plataforma, en el diagrama y en la matriz. El correo y la contraseña son datos de acceso, no información del negocio, así que no van en este nivel. Se conservaron los flujos de negocio del Prestador de Servicio ("Perfil", "Disponibilidad", "Tarifa" y "Estado del servicio"): el perfil es lo que el Administrador verifica y la disponibilidad decide qué solicitudes recibe. Quitarlos dejaría al prestador casi sin relación con el sistema. Además, el flujo "Categorías" del Administrador, que estaba en la matriz, se agregó al diagrama para que los dos coincidan. | [diagrama-de-contexto.mmd](01-inicio/diagrama-de-contexto.mmd), [diagrama-de-contexto.png](01-inicio/diagrama-de-contexto.png), [diagrama-de-contexto.md](01-inicio/diagrama-de-contexto.md) | #41 |

## 2. Comentarios de la defensa oral

| # | Observación del PC2 | Qué se cambió | Archivo(s) | Issue |
| --- | --- | --- | --- | --- |
| 2 | Faltan varios RF; probablemente aparezcan al desarrollar. | Cada requerimiento que apareció al construir se gestionó como brecha: issue con la etiqueta `brecha`, decisión (cubierta o diferida) con su justificación y cambio propagado a RF, CU, `.feature` e issue. Se registraron 11 brechas; las tres primeras salieron de los hallazgos bloqueantes de la revisión de factibilidad (filas 5 a 7). | [brechas-de-requerimientos.md](07-construccion/brechas-de-requerimientos.md), [plantilla de brecha](../.github/ISSUE_TEMPLATE/brecha.md) | #42 |
| 3 | Les cuesta llevar el control de los cambios. | El trabajo se llevó en un tablero de GitHub Projects: cada corrección, brecha, caso de uso y tarea es un issue con responsable y fase, y se cierra con el PR que la atiende. `main` quedó protegida: todo cambio entra por un PR con al menos una aprobación de otro integrante. La plantilla de PR pide el issue, los documentos actualizados, la fila de este registro o de brechas que atiende y el uso de IA. | [plantilla de PR](../.github/pull_request_template.md), [plantilla de tarea](../.github/ISSUE_TEMPLATE/tarea.md), este archivo | #43 |
| 4 | Las decisiones no van parejas entre los integrantes. | Las decisiones que no salen de los documentos quedan escritas en un solo lugar: las de cada caso de uso en su `spec.md` y `plan.md` (resultado de `/speckit-clarify` y de la revisión del ingeniero), y las que se apartan de los lineamientos en `decisiones-de-diseno.md`. Se aprueban en la revisión cruzada del PR. | [specs/](../specs/), [decisiones-de-diseno.md](07-construccion/decisiones-de-diseno.md) | #44 |

## 3. Recomendaciones de la revisión de factibilidad

### 3.1 Requerimientos y casos de uso

| # | Observación del PC2 | Qué se cambió | Archivo(s) | Issue |
| --- | --- | --- | --- | --- |
| 5 | CU-01-H1: la ubicación y la zona de cobertura son texto libre, sin regla de coincidencia. | La ubicación de la solicitud y la zona de cobertura del prestador se eligen del catálogo de provincias y cantones de Costa Rica (*changesets* 011-01 y 011-03). La regla de coincidencia quedó escrita en RF-03 y la aplica el CU-03: una solicitud le llega a un prestador si su perfil está activo, su categoría está entre las del prestador y su cantón entre sus cantones de cobertura. | RF-01, RF-02, RF-03, CU-01, CU-02, CU-03 y sus `.feature`, [brechas 1 y 6](07-construccion/brechas-de-requerimientos.md) | #45 |
| 6 | CU-01-H2: la solicitud "Pendiente" no se puede cancelar ni vence, y sus estados no están definidos. | Se definieron los estados de la solicitud ("Pendiente", "Cancelada" y "Contratada") con una tabla de transiciones en CU-01, y el flujo alternativo FA-06 para cancelar una solicitud pendiente, con sus escenarios FA-06a a FA-06d. RF-01 enumera los estados. La solicitud no vence: el Cliente la cancela si ya no la necesita. | [RF-01](02-requerimientos/funcionales/RF-01-publicar-solicitud-de-servicio.md), [CU-01](03-casos-de-uso/CU-01-publicar-solicitud-de-servicio.md), [CU-01.feature](04-pruebas/CU-01-publicar-solicitud-de-servicio.feature), brecha 2 | #46 |
| 7 | CU-09-H1: la cuenta del Administrador no se crea en ningún artefacto. | La cuenta se crea con el *changeset* de datos iniciales 005, con el hash de la contraseña tomado de la variable `ADMIN_PASSWORD_HASH`; la guía de ambiente explica cómo generarlo y cuál es la cuenta de demostración. | `005-insert-admin-account.sql`, `.env.example`, [ambiente-de-desarrollo.md](06-configuracion/ambiente-de-desarrollo.md), brecha 3 | #47 |
| 8 | CU-04-H2: no se dice de dónde sale la tarifa final. | La tarifa final del servicio es la tarifa propuesta por el prestador contratado. El Cliente solo envía cuál respuesta elige, nunca un monto. | [CU-04](03-casos-de-uso/CU-04-contratar-prestador.md), [RF-05](02-requerimientos/funcionales/RF-05-contratar-prestador.md), `specs/014-hire-provider/plan.md` | #48 |
| 9 | CU-12-H2: un servicio cancelado no tiene tarifa final, pero la columna es `NOT NULL`. | Diferida. En el núcleo un servicio solo se crea al contratar, siempre con tarifa, y la cancelación de servicios (CU-15) no se construyó. Cuando se construya, un *changeset* nuevo ajusta la columna. | — | #49 |
| 10 | CU-08-H2: la unicidad del teléfono no está en la base ni en el `.feature`. | Con el registro de cuenta de cliente (CU-08) se agregaron el nombre completo y el teléfono a `user_accounts`, con la restricción `UNIQUE` del teléfono, y el registro rechaza un teléfono ya usado con el código 2004. El escenario de teléfono repetido no se agregó al `.feature`; la regla la cubre la prueba unitaria del *handler*. | *changeset* 018-02, `RegisterClientAccountHandler` | #49 |
| 11 | CU-10-H1: "Rechazado" es un estado sin salida. | Diferida: el CU-10 se construyó con aprobar y rechazar, pero reenviar un perfil rechazado y corregido no entró en el núcleo. Quedó registrado como brecha 15. | [brechas-de-requerimientos.md](07-construccion/brechas-de-requerimientos.md) | #50 |
| 12 | CU-11-H1: no se definen los efectos de desactivar una categoría. | Al desactivar, el sistema indica cuántas solicitudes pendientes usan la categoría y pide confirmación; la categoría deja de ofrecerse al publicar y las solicitudes ya publicadas la conservan con su rango. | [CU-11](03-casos-de-uso/CU-11-mantener-categorias-de-servicio.md), [CU-11.feature](04-pruebas/CU-11-mantener-categorias-de-servicio.feature), `specs/021-service-categories/` | #51 |
| 13 | CU-05-H1, CU-15-H2, CU-16-H1, CU-17-H1: caminos de falla del dinero sin flujo. | Diferida: el núcleo usa pago en efectivo y el procesador de pagos no se construyó, así que esos fallos no ocurren en el alcance entregado. | brecha 4 | #52 |
| 14 | T-02, T-03: no hay canal de notificación ni pantallas de navegación. | Los avisos son listas dentro de la aplicación que se actualizan solas cada 5 segundos: solicitudes disponibles del prestador (CU-03), respuestas de los prestadores (CU-04), servicios contratados (CU-04) y seguimiento del servicio con aviso de cada cambio de estado (CU-05). | CU-03, CU-04, CU-05, [RF-06](02-requerimientos/funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md), brecha 8 | #53 |
| 15 | T-07: la visión dice "aplicación móvil" y el diseño es una SPA web. | La solución propuesta y la visión dicen "aplicación web adaptable a móviles". | [problema-y-vision.md](01-inicio/problema-y-vision.md) | #54 |
| 16 | Hallazgos menores por CU: longitudes, formatos, paginación, escenarios faltantes. | Los de los casos de uso construidos se resolvieron en su `spec.md` (por ejemplo, las longitudes máximas y los escenarios FA-01d a FA-01h del CU-01). Los de los casos de uso fuera del núcleo se difieren hasta que se construyan. | `specs/`, CU-01 y su `.feature` | #55 |

### 3.2 Modelo de datos y base de datos

| # | Observación del PC2 | Qué se cambió | Archivo(s) | Issue |
| --- | --- | --- | --- | --- |
| 17 | T-01: no hay modelo de datos. | Diagrama entidad-relación con las tablas construidas en el núcleo (incluidas las del perfil del prestador del CU-02 y las columnas de la decisión del CU-10) y las planificadas para CU-16, RF-14 y las notificaciones de verificación (brecha 14), marcadas como tales, enlazado desde los lineamientos de la base de datos. | [modelo-er.mmd](05-diseno/diagramas/modelo-er.mmd), [modelo-er.png](05-diseno/diagramas/modelo-er.png), [lineamientos-base-de-datos.md](05-diseno/lineamientos-base-de-datos.md) | #56 |
| 18 | T-05: faltan los estados de perfil, solicitud, respuesta, liquidación, reserva y pago. | Los estados de las tablas construidas son restricciones `CHECK`: solicitud (011-02 y 014-03), respuesta (014-01) y servicio (014-02 y 015-01). Los de perfil, liquidación, reserva y pago se agregan con sus casos de uso. | *changesets* 011-02, 014-01, 014-02, 014-03 y 015-01 | #49 |
| 19 | CU-05-H2: el servicio no guarda la hora ni el autor de cada cambio de estado. | Tabla `service_status_history` con el estado anterior, el nuevo, el autor y la hora de cada cambio. | *changeset* 015-02 | #49 |
| 20 | T-08: concurrencia y duplicados. | Restricciones `UNIQUE` para una respuesta por prestador y solicitud (014-01), un servicio por solicitud (014-02) y un descarte por prestador y solicitud (013-01), y bloqueo pesimista al contratar y al cambiar el estado del servicio. La calificación única por servicio se agrega con CU-06. | *changesets*, [decisiones-de-diseno.md](07-construccion/decisiones-de-diseno.md) | #49 |

### 3.3 Arquitectura y backend

| # | Observación del PC2 | Qué se cambió | Archivo(s) | Issue |
| --- | --- | --- | --- | --- |
| 21 | T-04: parámetros sin lugar de configuración. | La duración de la sesión (`JWT_EXPIRATION`), los contextos de Liquibase, los puertos y el origen del frontend están en `application.yaml` con valores por variable de ambiente, documentados en la guía. Los 5 intentos y los 15 minutos de bloqueo quedaron como constantes de `UserAccountEntity`. El límite de ₡30 000 pertenece a la liquidación (CU-17), que no se construyó, y la solicitud no vence (fila 6). | `application.yaml`, [ambiente-de-desarrollo.md](06-configuracion/ambiente-de-desarrollo.md) | #57 |
| 22 | CU-09-H2: la sesión dura 5 h fijas en el código sin documentar. | La duración se documentó en CU-09 y pasó a ser el parámetro `JWT_EXPIRATION`. | [CU-09](03-casos-de-uso/CU-09-iniciar-sesion.md), `application.yaml` | #58 |
| 23 | T-09: matriz de permisos incompleta. | Tabla rol × ruta en los lineamientos del backend con todas las rutas implementadas, coherente con `WebSecurityConfig`. Cada PR que agrega una ruta agrega su fila. | [lineamientos-backend.md](05-diseno/lineamientos-backend.md) | #59 |
| 24 | T-06: el plazo de 5 s de RF-06 no se cumple con una consulta periódica de 5 s. | El plazo de RF-06 pasó a 10 segundos, con listas que se actualizan cada 5 segundos. | [RF-06](02-requerimientos/funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md) | #60 |

### 3.4 Frontend

| # | Observación del PC2 | Qué se cambió | Archivo(s) | Issue |
| --- | --- | --- | --- | --- |
| 25 | T-11: ejemplos que no coinciden con los CU; `doPost` se da por existente y no existe. | Los lineamientos usan ejemplos del código real y describen la sesión (token, interceptor del 401, `RequireSession` y `RequireRole`). `http.service.ts` tiene `doGet`, `doPost` y `doPatch`, que son las que usan los casos de uso; `doPut` y `doDelete` se agregan cuando un caso de uso las necesite. | [lineamientos-frontend.md](05-diseno/lineamientos-frontend.md), `frontend/src/services/http.service.ts` | #61 |

## 4. Otros cambios

No son observaciones del PC2, pero cambian los documentos del PC2.

| # | Cambio | Motivo | Archivo(s) | Issue |
| --- | --- | --- | --- | --- |
| O1 | Código, base de datos y *commits* en inglés; documentación en español. | Indicación del profesor en la defensa del PC2 y lineamientos del PC3. | `backend/`, `frontend/`, *changeset* 003, lineamientos | #35, #36, #37 |
| O2 | Desarrollo guiado por especificaciones con GitHub Spec Kit: constitución del proyecto y una carpeta `specs/<issue>-<nombre>/` por caso de uso antes de implementarlo. | Modelo del repositorio de referencia del profesor. | `.specify/`, [specs/](../specs/), `AGENTS.md` | #38 |
| O3 | Carpetas nuevas del PC3. | Estructura del enunciado del PC3. | [07-construccion/](07-construccion/), [08-resultados-de-pruebas/](08-resultados-de-pruebas/), [09-uso-de-ia/](09-uso-de-ia/), [README.md](README.md) | — |
