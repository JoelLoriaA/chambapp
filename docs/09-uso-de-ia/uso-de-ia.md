# Uso de inteligencia artificial

Declaración de las herramientas de IA que el grupo usó en el PC3, cómo se
configuraron y para qué se usaron. Cada *pull request* declara además su propio
uso de IA en la sección "Uso de IA" de la
[plantilla de PR](../../.github/pull_request_template.md).

La regla del grupo es que la IA propone y el integrante decide: ningún cambio
entra a `main` sin que su autor lo revise, lo pruebe contra los escenarios del
`.feature` y otro integrante apruebe el *pull request*.

## Herramientas

| Herramienta | Tipo | Quién la usó | Para qué | Modalidad |
| --- | --- | --- | --- | --- |
| Claude Code con Claude Opus | Agente de código en la terminal y VS Code | Joel, Emanuel | Implementar los casos de uso a partir de su *spec* con `/speckit-implement` (backend y frontend), aprobando cada paso (CU-01, CU-04, CU-05, CU-09 y CU-11). | Plan Pro |
| Claude Code con Claude Sonnet | Agente de código | Joel, Emanuel | Tareas más pequeñas: ambiente, documentos, registro de decisiones y correcciones puntuales, para cuidar la cuota del plan. Emanuel lo usó también para la *spec*, el plan, las tareas y la implementación del CU-03. | Plan Pro |
| Claude (chat en claude.ai) | Asistente | Joel, Emanuel | Planificar el reparto, revisar el código contra los lineamientos, resolver conflictos de *merge*, guiar las pruebas en el navegador y redactar documentos. | Plan Pro |
| GitHub Copilot (agente en VS Code) | Asistente y agente | Paolo | Escribir la *spec* del CU-05 e implementar el CU-08 siguiendo su *spec* y sus tareas, aprobando cada paso. | Copilot Free (plan básico) |
| DeepSeek Coder (agente en la extensión Continue de VS Code) | Agente de código | Paolo | Modelo entidad-relación y lineamientos de la base de datos (#69) y *spec*, plan y tareas del CU-10 (#86). | Gratuito |
| Google Antigravity | Entorno de desarrollo con agentes | Paolo | Apoyo en la construcción de sus casos de uso. | Gratuito |
| Google Stitch | Generador de interfaces | Joel, Paolo, Emanuel | Prototipos de las pantallas de los casos de uso (PC2), que sirven de estructura para el frontend. Emanuel hizo los primeros bocetos y Joel y Paolo los terminaron y los subieron. | Gratuito |
| Claude Design | Generador de diseño visual | Joel | Maqueta de la identidad visual (tipografía, colores e iconos) que se aplica en la pasada de estilo. | Plan Pro |

## Configuración y *skills*

| Elemento | Ubicación | Propósito |
| --- | --- | --- |
| GitHub Spec Kit 1.4.0 | `.specify/` | Flujo de trabajo por especificación: cada caso de uso tiene una carpeta en [specs/](../../specs/) con `spec.md`, `plan.md`, `tasks.md` y sus anexos. Instalado para Claude Code y para Copilot. |
| *Skills* de Spec Kit | `.claude/skills/` y `.github/skills/` | `speckit-specify`, `speckit-clarify`, `speckit-plan`, `speckit-tasks`, `speckit-analyze`, `speckit-checklist`, `speckit-converge`, `speckit-implement` y `speckit-constitution`. Las mismas *skills* para los dos agentes. |
| Constitución | [`.specify/memory/constitution.md`](../../.specify/memory/constitution.md) | Principios no negociables del proyecto, tomados de los lineamientos del PC2 y del repositorio de referencia. El agente la consulta en cada paso. |
| Instrucciones del agente | [`AGENTS.md`](../../AGENTS.md) y [`CLAUDE.md`](../../CLAUDE.md) | Pila del proyecto, documentos que leer antes de escribir código, verificación obligatoria (`./gradlew build`, `npm run build`, `npm run lint`) y límites: no tocar las pruebas de estructura, Checkstyle, dependencias, `.env` ni la configuración de seguridad, no hacer *commit* ni *push*, y reportar toda decisión fuera de la *spec*. `CLAUDE.md` solo importa `AGENTS.md`, para que los dos agentes lean las mismas reglas. |
| Pruebas de estructura | `StructureValidationTests` y `ArchUnitFacadeConstrains` | Verifican automáticamente las capas y convenciones del backend, así que el código generado no puede romper la arquitectura sin que falle la compilación. |

## Flujo de trabajo con IA

1. **Especificar.** El responsable del caso de uso genera la *spec* desde el
   caso de uso, su RF y su `.feature` (`/speckit-specify`) y resuelve las
   dudas (`/speckit-clarify`). Lo que el caso de uso no define se decide en
   el grupo antes de seguir.
2. **Planificar.** `/speckit-plan` y `/speckit-tasks` producen el plan y las
   tareas por historia de usuario. El integrante revisa que el plan respete
   los lineamientos y marca las tareas manuales con su nombre.
3. **Implementar.** `/speckit-implement` ejecuta las tareas y corre la
   verificación de `AGENTS.md`. Al terminar, el agente reporta los archivos
   tocados y las decisiones que tomó fuera de la *spec*; el integrante las
   aprueba o las corrige, y las aprobadas quedan en `plan.md` o en
   [decisiones-de-diseno.md](../07-construccion/decisiones-de-diseno.md).
4. **Probar.** El integrante ejecuta los escenarios del `.feature` en el
   navegador con la aplicación integrada. Los resultados y las evidencias
   están en [resultados-pruebas.md](../08-resultados-de-pruebas/resultados-pruebas.md).
5. **Integrar.** El integrante hace los *commits* y abre el *pull request*;
   el agente no hace *commit* ni *push*. Otro integrante lo revisa y lo
   aprueba antes de fusionarlo.

## Labores del ingeniero y de la IA

| Labor | Ingeniero | IA |
| --- | --- | --- |
| Requerimientos, casos de uso y `.feature` | Redacta y decide | Revisa redacción y consistencia |
| Alcance del núcleo y brechas | Decide y justifica | Señala huecos al especificar |
| *Spec*, plan y tareas | Revisa y aprueba | Genera el borrador |
| Código | Revisa el diff, corrige y aprueba | Genera el código y corre la verificación |
| Decisiones fuera de la *spec* | Aprueba o descarta | Las propone y las reporta |
| Pruebas en navegador | Ejecuta y registra | Propone los pasos |
| Conflictos de *merge* | Decide qué se conserva | Propone la resolución |
| *Commits*, PR, revisión y *merge* | Los hace | No participa |

## Usos concretos

Cada fila resume la sección "Uso de IA" del *pull request* correspondiente.
"Verificó" indica quién ejecutó las pruebas y quién aprobó el PR.

| # | Artefacto o parte | Herramienta | Qué se pidió | Qué se aceptó, cambió o descartó | Verificó |
| --- | --- | --- | --- | --- | --- |
| 1 | CU-09 Iniciar sesión (#70) | Claude Code: Sonnet (backend) y Opus (frontend); Claude chat | Implementar las tareas de `specs/019-login/` y planificar las pruebas | Se aceptó; en la revisión se pidió limpiar la caché de React Query al cerrar sesión | Emanuel (navegador), Joel (revisión) |
| 2 | CU-11 crear categorías (#71) | Claude Code Opus | Implementar el frontend del CU-11 | Se corrigió `obtenerMensajeDeError` por `getErrorMessage` en las tareas antes de implementar | Joel (navegador), revisor del PR |
| 3 | CU-01 Publicar solicitud (#72) | Claude Code Opus y Sonnet; Claude chat | Implementar `specs/011-publish-request/` y actualizar los documentos del CU | Se aceptó; en el merge se conservaron los códigos de error de ambos lados | Joel (navegador), revisor del PR |
| 4 | CU-04 Contratar prestador (#73) | Claude Code Opus; Claude chat | Implementar `specs/014-hire-provider/` | Se aprobaron 8 decisiones fuera de la *spec*, registradas en `plan.md` | Joel (navegador), revisor del PR |
| 5 | CU-05 Seguir estado del servicio (#74) | GitHub Copilot (*spec*); Claude Code Opus y Sonnet | Escribir la *spec* e implementarla | Se movió `ServiceStatus` a `utils/` y se corrigió la pantalla que seguía consultando después de un 4011 | Joel (navegador), Paolo (revisión) |
| 6 | CU-03 Responder a solicitud (#77) | Claude Code Sonnet; Claude chat | *Spec*, plan, tareas e implementación con `/speckit-*` | Se aceptó con regla de coincidencia provisional (brecha 6) | Emanuel (API y navegador), Joel (revisión) |
| 7 | CU-08 Registrar cuenta de cliente (#75) | GitHub Copilot | Implementar la *spec* del CU-08 aprobando cada paso | Se pidió corregir el *changeset* 018-02 (orden y teléfonos repetidos) | Paolo (navegador), Joel (revisión) |
| 8 | CU-11 desactivar categoría (#76) | Claude Code Opus; Claude chat | Ampliar la *spec* con FA-02 e implementarla | Se aceptaron 8 decisiones, entre ellas contar solo las solicitudes pendientes | Joel (navegador), Paolo (revisión) |
| 9 | CU-02 Registrar perfil de prestador (#85) | Claude Code Sonnet; Claude chat | *Spec*, plan, tareas e implementación | Se aceptó; se agregó el enlace al registro de cliente en el inicio de sesión | Emanuel (API, esquema y navegador), Joel (revisión) |
| 10 | Modelo entidad-relación (#69) | DeepSeek Coder (Continue) | Generar el modelo desde los *changesets* y las entidades | Se descartaron la tabla de liquidaciones y un tema de colores fosforescente; dos rondas de cambios pedidos en la revisión | Paolo, Joel (revisión contra los *changesets*) |
| 11 | *Spec* del CU-10 (#86) | DeepSeek Coder (Continue) | *Spec*, plan, modelo de datos y tareas alineados con el CU-02 | En la revisión se pidió quitar `updatable = false` de `decided_by`, que impedía guardar quién decidió | Paolo, Joel (revisión) |
| 12 | Documentos de cierre (estado, resultados, brechas, decisiones, `cambios-pc2-pc3.md`, este documento y la guía de ambiente) | Claude chat | Redactar los documentos a partir del repositorio, los PR y las evidencias | Joel corrigió interpretaciones (por ejemplo, conservar los flujos de negocio del prestador en el diagrama de contexto) | Joel |
| 13 | Prototipos de pantallas (PC2) e identidad visual | Google Stitch y Claude Design | Prototipos por caso de uso y una maqueta en tema claro y oscuro | Se usó la estructura de Stitch con el acento amarillo de la maqueta; el tema claro se cambió después de la paleta cálida a una neutra | Joel |
| 14 | Pasada de estilo del frontend e inicios por rol (#89) | Claude Code; Claude chat | Aplicar la identidad visual a todas las pantallas sin cambiar textos, rutas ni flujos; después, formas y tipografía inspiradas en apps de movilidad, inicios con resumen y paleta clara neutra | Se pidieron correcciones en cinco rondas: menú en una fila y tabla sin cortes, borde en los campos por contraste, quitar accesos repetidos en los inicios, agregar "Inicio" al menú del Administrador y cambiar la paleta clara | Joel (navegador, temas claro y oscuro, 375 px), Claude chat (revisión del PR) |
| 15 | CU-10 Verificar prestador, backend (#86) | DeepSeek Coder (Continue) | Implementar las tareas T001–T023 de `specs/020-verify-provider/` y escribir el traspaso al frontend | Se aceptó; al probarlo con la base desde cero se renombró la consulta del detalle, que chocaba con la del CU-02 | Joel (base desde cero y API), Paolo (pruebas unitarias) |
| 16 | CU-10 Verificar prestador, frontend (#93) | Claude Code; Claude chat | Implementar las tareas T026–T040 con el estilo nuevo y `PUT` en lugar de `POST` | Se aceptó; se sacó del PR un cambio a las brechas que el agente hizo sobre una versión vieja y se corrigió un espacio en `http.service.ts` | Joel (navegador, 10 escenarios), Emanuel (revisión) |
| 17 | Mapa de la zona de la solicitud (#90) | Claude Code Sonnet; Claude chat | Mapa interactivo con `maplibre-gl` en el detalle de la solicitud disponible | En la revisión se pidió quitar la consulta en vivo a Nominatim (se generó un archivo fijo con los 84 cantones), mantener el mapa ante errores de tiles después de cargar, usar Positron, acortar el texto y usar exportación nombrada | Emanuel (navegador, claro, oscuro, 375 px y sin conexión), Joel (revisión) |

## Errores de la IA detectados y corregidos

Ejemplos de lo que la revisión humana encontró en el código o en el plan
generado:

| Caso | Qué pasó | Cómo se detectó | Corrección |
| --- | --- | --- | --- |
| CU-05 | Una *feature* del frontend importaba el tipo `ServiceStatus` desde otra, contra los lineamientos del frontend. | Revisión del código contra `lineamientos-frontend.md` | Se movió a `utils/serviceStatus.ts`. |
| CU-05 | Con un servicio inexistente (4011) la pantalla mostraba los datos anteriores y seguía consultando. | Prueba en el navegador | Se corrigió y se volvió a probar. |
| CU-11 | Las tareas usaban `obtenerMensajeDeError`, una función que no existe (el código está en inglés: `getErrorMessage`). | Revisión de `tasks.md` antes de implementar | Se corrigió en las tareas. |
| CU-08 | El *changeset* 018-02, generado con Copilot, quedaba antes de los datos de demostración: en una base nueva fallaban los *inserts* de las cuentas de demostración por `NOT NULL`, y en una base existente el teléfono de relleno se repetía y fallaba el `UNIQUE`. | Revisión del PR #75 | Se movió el *changeset* al final y se asignó un teléfono distinto a cada cuenta existente. |
| Pasada de estilo | Los campos sin borde y las tarjetas rellenas no alcanzaban el contraste de 3:1 contra el fondo; el agente lo reportó, pero lo dejó así. La primera versión de los inicios tenía tres accesos al mismo destino y el Administrador no tenía "Inicio" en el menú. | Revisión del reporte del agente y prueba en el navegador con las tres cuentas | Se agregó un borde con contraste de 3:1, se quitaron los accesos repetidos y se agregó "Inicio" al menú del Administrador. |
| CU-10 | La consulta del detalle se generó con el mismo nombre de clase que una del CU-02 (`GetProviderProfileQueryImpl`). Spring les daba el mismo nombre de componente y el backend no arrancaba, aunque las 277 pruebas unitarias pasaban. | Prueba con la base desde cero antes de fusionar el #86 | Se renombró a `GetProviderProfileReviewQuery` y se volvió a probar. |
| CU-10 | La *spec* generada declaraba `decided_by` con `updatable = false`; como el perfil ya existe cuando se aprueba o se rechaza, Hibernate nunca habría guardado quién decidió. | Revisión del PR #86 | Se pidió quitar el atributo antes de implementar. |

## Limitaciones encontradas

- **Cuota del plan.** La implementación con Opus consume la cuota rápido; por
  eso se reservó para `/speckit-implement` y se usó Sonnet para el resto, con
  un chat nuevo del agente por tarea para no arrastrar contexto.
- **Contexto entre ramas.** El agente no conoce lo que otro integrante tiene
  en su rama; los conflictos al integrar (`ErrorCode`, rutas, repositorios)
  los resolvió el grupo.
- **Decisiones fuera de la *spec*.** Cuando la *spec* no cubría algo, el
  agente tomaba decisiones razonables pero no siempre alineadas con los
  lineamientos; por eso `AGENTS.md` le exige reportarlas y el integrante las
  revisa una por una.
- **Pruebas de interfaz.** La IA no ejecuta las pruebas en el navegador; las
  hizo cada integrante, y algunos casos (por ejemplo, la categoría ya inactiva
  del CU-11) solo se pudieron cubrir con pruebas unitarias.
- **Sesiones de prueba del agente.** En la pasada de estilo, el agente no pudo
  entrar con una sesión real; revisó las pantallas con datos de ejemplo en una
  página temporal que después borró. La revisión con las cuentas reales la
  hizo Joel.
- **Pruebas unitarias sin Spring.** Las pruebas de los *handlers* usan *mocks*
  y no levantan la aplicación, así que no detectan errores de arranque como
  nombres de componente repetidos. Por eso cada PR que toca el backend se
  prueba además con la base desde cero.
- **Dependencias del frontend.** `npm install` reporta 11 vulnerabilidades de
  severidad moderada en dependencias que ya estaban antes del cierre; agregar
  `maplibre-gl` no sumó ninguna. No se
  corrió `npm audit fix` a horas de la entrega, porque puede cambiar versiones
  y romper la compilación; queda pendiente revisarlas.

## Partes sin IA

- La ejecución de los escenarios en el navegador y las capturas de evidencia.
- Las decisiones de alcance del núcleo y las consultas al profesor.
- La revisión y la aprobación de cada *pull request*.
- Los *commits*, las fusiones y la creación de los issues.
- La exportación del diagrama de contexto en mermaid.live.
