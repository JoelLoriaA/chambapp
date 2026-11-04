# Ingeniería de contexto para agentes de IA

**Curso:** IF-6100, Análisis y Diseño de Software · II Ciclo 2026
**Profesor:** MSc. Leonardo Camacho Navarro
**Grupo:** 2 · **Proyecto:** ChambApp

| Integrante | Carné | Parte a cargo |
|------------|-------|---------------|
| Jorge Paolo Arellano Maroto | [carné omitido] | Parte 1: conceptos y herramientas |
| Emanuel Bolívar Araya Sanabria | [carné omitido] | Parte 2: especificaciones y estándares |
| Joel Loría Arcia | [carné omitido] | Parte 3: proceso, demostración y hallazgos |

**Repositorio de la prueba:** https://github.com/JoelLoriaA/chambapp-if6100
**Commit base de ambas corridas:** `ff036327c8bb8d20c176dfe81e055f5744c12e31` (tag `investigacion-base`)

## Índice

1. [Glosario](#1-glosario)
2. [Inicio del análisis](#2-inicio-del-análisis)
3. [Ingeniería de contexto](#3-ingeniería-de-contexto)
4. [Herramientas y su contexto](#4-herramientas-y-su-contexto)
5. [Proceso aplicado en la prueba](#5-proceso-aplicado-en-la-prueba)
6. [Hallazgos](#6-hallazgos)
7. [Conclusiones y recomendaciones para ChambApp](#7-conclusiones-y-recomendaciones-para-chambapp)
8. [Referencias](#8-referencias)
9. [Anexos](#9-anexos)

---

## 1. Glosario

| Término | Definición | Relación con el tema | Ref. |
| :--- | :--- | :--- | :--- |
| **Agente de IA (AI Agent)** | Software autónomo construido sobre un LLM que interpreta el estado del repositorio, decide qué acciones tomar y ejecuta herramientas para modificar o analizar código con supervisión humana limitada. | Es quien consume el contexto configurado en ChambApp (AGENTS.md, spec) para generar código alineado con la arquitectura. | [1](#ref-1) |
| **Modelo de Lenguaje (LLM)** | Red neuronal entrenada sobre grandes volúmenes de texto y código que genera la siguiente secuencia de tokens según la probabilidad aprendida. | Es el componente que procesa el contexto inyectado y produce las sugerencias de código; sin contexto adecuado, completa con patrones genéricos. | [2](#ref-2) |
| **Prompt** | Instrucción puntual que el usuario envía al modelo en una interacción concreta. Por sí solo no garantiza alineación con la arquitectura del proyecto. | Es el punto de entrada de la tarea; en la corrida A es el único insumo, mientras que en la corrida B se complementa con el ecosistema de contexto. | [3](#ref-3) |
| **Ingeniería de Prompts (Prompt Engineering)** | Práctica centrada en redactar instrucciones claras y específicas para obtener mejores respuestas del modelo en una interacción dada. | Se ocupa de “cómo preguntar”; no resuelve qué información del repositorio debe estar disponible antes de preguntar. | [4](#ref-4) |
| **Contexto** | Conjunto de información que el agente recibe antes de actuar: reglas del proyecto, especificaciones, estructura de archivos, convenciones y estado del código. | Es lo que permite que el agente distinga entre una implementación genérica y una que respeta la arquitectura de ChambApp. | [5](#ref-5) |
| **Ventana de Contexto** | Cantidad máxima de tokens que el modelo puede procesar en una sola llamada, incluyendo instrucciones, archivos adjuntos e historial. | Limita cuánta documentación y código se pueden proporcionar simultáneamente; obliga a priorizar qué información incluir. | [6](#ref-6) |
| **Ingeniería de Contexto (Context Engineering)** | Práctica de organizar y seleccionar la información que el agente recibe antes y durante la ejecución, para que sus decisiones se alineen con las reglas y la arquitectura del proyecto. | Es el eje de esta investigación: cómo estructurar ChambApp (AGENTS.md, spec, reglas) para reducir suposiciones incorrectas del agente. | [4](#ref-4) |
| **Archivo de instrucciones (`AGENTS.md`)** | Documento en la raíz del repositorio que declara comandos de build, convenciones de código, estructura del proyecto y límites para el agente. Se complementa con archivos por subdirectorio cuando el proyecto lo requiere. | Le da al agente las reglas que no puede inferir del código; se usó en la corrida B (anexo A). | [7](#ref-7) |
| **Skill** | Mecanismo por el cual un agente puede cargar capacidades o instrucciones adicionales de forma modular. En ecosistemas como Anthropic se implementa mediante archivos `SKILL.md`. **ChambApp no utilizó este mecanismo.** | Es una forma posible de ampliar lo que el agente sabe hacer, pero no forma parte del experimento realizado en ChambApp. | [8](#ref-8) |
| **MCP (Model Context Protocol)** | Protocolo abierto que permite a un agente obtener contexto externo (recursos, herramientas, prompts) bajo demanda mediante servidores. **ChambApp no integró MCP en este experimento.** | Vía posible para consultar esquemas o servicios sin copiarlos al prompt; escenario futuro, no implementado (sección 3.3). | [9](#ref-9) |
| **Especificación (Spec)** | Documento que describe requerimientos, reglas de negocio y criterios de aceptación de una funcionalidad, redactado de forma que tanto personas como agentes puedan interpretarlo. | La corrida B usó `docs/specs/CU-11-categorias.md` (anexo B) para que el agente implementara solo lo pedido. | [10](#ref-10) |
| **Desarrollo Guiado por Especificaciones** | Enfoque en el que las especificaciones se escriben primero y se usan como fuente de verdad para la implementación, tanto por desarrolladores como por agentes. | ChambApp adoptó este enfoque para que el agente no inventara reglas de negocio ausentes en el código. | [11](#ref-11) |
| **Alucinación** | Respuesta del modelo que suena plausible pero contiene información falsa o inventada, como clases, métodos o dependencias que no existen en el proyecto. | Riesgo que el contexto busca reducir. En la prueba no hubo alucinaciones en sentido estricto: los errores de la corrida A fueron decisiones contrarias a los lineamientos (sección 6). | [12](#ref-12) |
| **Memoria del Agente** | Capacidad de retener información entre interacciones para no repetir instrucciones ya proporcionadas. | Puede trasladar contexto de una sesión a otra; por eso se desactivó Copilot Memory entre las corridas. | [13](#ref-13) |
| **Modo Agent / Modo Ask** | Modos de operación de GitHub Copilot Chat: Ask responde sin modificar archivos; Agent puede editar código y ejecutar comandos. | Las dos corridas se hicieron en modo Agent, que es el que permite al agente editar el repositorio y ejecutar la verificación. | [1](#ref-1) |

---

## 2. Inicio del análisis

### 2.1 Preguntas de partida
* ¿Cómo influye disponer de un contexto estructurado (`AGENTS.md`, especificaciones y reglas de arquitectura) en la precisión del código generado por un agente, en comparación con una instrucción aislada?
* ¿Puede el agente respetar la arquitectura en capas de ChambApp (Backend Java/Spring Boot, Frontend TypeScript) sin que esas reglas estén explícitas en el repositorio?
* ¿Qué mecanismos (archivos de instrucciones, documentación, servicios externos como MCP) permiten que el agente obtenga el contexto necesario sin duplicar información en cada prompt?

### 2.2 Primeras fuentes consultadas

* **AGENTS.md — estándar oficial.** Documento que define el formato y propósito de los archivos de instrucciones para agentes. Ver [7](#ref-7).
* **Anthropic Engineering: Effective context engineering for AI agents.** Artículo que distingue ingeniería de contexto de ingeniería de prompts y describe estrategias de gestión de contexto. Ver [4](#ref-4).
* **Model Context Protocol — Specification.** Especificación de los primitivos (prompts, resources, tools) que un servidor MCP puede exponer a un agente. Ver [9](#ref-9).
* **Repositorio de ChambApp (IF6100).** Código fuente, especificaciones y archivos de contexto del proyecto. Ver [5](#ref-5).
* **Estándar ISO/IEC/IEEE 29148:2018.** Norma para la redacción de especificaciones de requisitos. Ver [10](#ref-10).
* **IEEE Spectrum: “Bullshit Index” Tracks AI Misinformation.** Artículo sobre el fenómeno de respuestas plausibles pero falsas en LLMs. Ver [12](#ref-12).

### 2.3 Decisiones de alcance
El experimento se limita a la implementación de **registrar y listar categorías** (RF-12 / CU-11) en el repositorio de ChambApp. Ambas corridas parten del mismo commit base `ff036327c8bb8d20c176dfe81e055f5744c12e31` (tag `investigacion-base`) para garantizar comparabilidad:
1. **Corrida A (sin contexto):** ejecutada en la rama `investigacion/corrida-a-sin-contexto` con una instrucción puntual en lenguaje natural, sin `AGENTS.md` ni especificaciones adjuntas. Se registran las suposiciones y errores del agente.
2. **Corrida B (con contexto):** ejecutada en la rama `investigacion/corrida-b-con-contexto` con el ecosistema de contexto completo: `AGENTS.md` (commit `926ca79`), la especificación `docs/specs/CU-11-categorias.md` (commit `711be74`) y las reglas de diseño backend/frontend.

Las limitaciones del experimento se detallan en la sección 6.4.

---

## 3. Ingeniería de contexto

### 3.1 Ingeniería de contexto frente a ingeniería de *prompts*

La ingeniería de prompts se concentra en la formulación de la instrucción: cómo redactar una petición para que el modelo la entienda. Técnicas como asignar un rol, incluir ejemplos o pedir razonamiento paso a paso pertenecen a este campo.

La ingeniería de contexto, en cambio, se ocupa de todo lo que el agente ve antes de actuar: las reglas del proyecto, los archivos de instrucciones, la estructura del repositorio y las especificaciones. Anthropic describe esta práctica como la evolución de la ingeniería de prompts: mientras esta última optimiza la instrucción, la ingeniería de contexto decide qué configuración de información produce el comportamiento deseado del modelo [4](#ref-4).

Para ChambApp la diferencia es concreta: una instrucción bien redactada no evitó que el agente de la corrida A tomara decisiones contrarias a la arquitectura, y en la corrida B, con `AGENTS.md` y especificación, esos errores no ocurrieron (sección 6). La ingeniería de contexto cubre los vacíos antes de que el agente los llene por su cuenta.

### 3.2 Archivos de instrucciones en el repositorio

**Propósito.** `AGENTS.md` es un documento dirigido a agentes, no a personas. Mientras un README explica cómo usar el proyecto, `AGENTS.md` declara cómo debe modificarse. El estándar oficial lo describe como “README for agents”: indica estructura, comandos de instalación, pruebas, convenciones y restricciones [7](#ref-7).

**Estructura recomendada.** Un `AGENTS.md` efectivo prioriza información accionable: los comandos exactos para compilar y probar (lo que el agente consulta con más frecuencia), la estructura del proyecto, las convenciones que no se infieren del código, el flujo de trabajo (ramas, commits, PR) y los límites, es decir, lo que el agente nunca debe hacer. Un archivo breve y preciso es más útil que uno exhaustivo: demasiadas reglas diluyen la atención del agente [7](#ref-7).

**Ejemplo en ChambApp.** El `AGENTS.md` de la corrida B (commit `926ca79`, [anexo A](evidencia/anexos/AGENTS.md)) declara la arquitectura en capas, los comandos de Gradle y npm con su carpeta, y los límites: no modificar las reglas de ArchUnit y Checkstyle, no agregar dependencias, no leer el `.env` y no hacer *commits*. No aparece como paso de lectura en la corrida B porque VS Code lo adjunta solo cuando `chat.useAgentsMdFile` está activado.

### 3.3 Cómo obtiene contexto un agente

Un agente de codificación no “lee el proyecto” de forma automática. Su contexto se compone de varias fuentes que el entorno (IDE, CLI, harness) ensambla antes de cada interacción:

**Código del repositorio.** El agente puede explorar archivos bajo demanda mediante herramientas de búsqueda y lectura. Sin instrucciones explícitas, tiende a imitar patrones locales, pero puede pasar por alto reglas que no están codificadas. En la corrida B, el agente leyó la spec (`Read CU-11-categorias.md`) y anunció que implementaría sus contratos antes de escribir código.

**Documentación del proyecto.** Archivos como `AGENTS.md`, especificaciones funcionales y documentación de arquitectura proporcionan reglas que el código por sí solo no expresa. En ChambApp, la especificación de CU-11 permitió al agente ceñirse a “registrar y listar categorías” sin extender el alcance; el `AGENTS.md` aportó las convenciones de arquitectura y los comandos de verificación [7](#ref-7).

**Servicios externos (MCP).** El Model Context Protocol define primitivos que un servidor puede exponer a un agente: recursos (datos de contexto), herramientas (funciones ejecutables) y prompts (plantillas) [9](#ref-9). Un agente conectado a un servidor MCP podría consultar el esquema de una base de datos PostgreSQL en el momento en que lo necesita, sin que ese esquema esté duplicado en el prompt.

**Ejemplo hipotético en ChambApp.** Si el proyecto integrara un servidor MCP para PostgreSQL, el agente podría solicitar la estructura de la tabla `categoria_servicio` antes de escribir una consulta, verificando nombres de columnas y tipos. Esto reduciría el riesgo de generar consultas con campos inexistentes. **Es importante señalar que ChambApp no implementó MCP en este experimento**; se menciona como una vía posible para futuras iteraciones, no como una capacidad existente.

### 3.4 Desarrollo guiado por especificaciones

En el desarrollo guiado por especificaciones, la especificación es la fuente de verdad: primero se define qué se construye y cómo se va a comprobar, y el código se genera a partir de ese documento [14](#ref-14). Para un agente de IA esto es decisivo, porque el agente no conoce las decisiones del equipo y llena con suposiciones todo lo que el contexto no le dice [4](#ref-4). En ChambApp, la corrida A lo muestra: sin especificación, el agente creó una ruta pública que nadie pidió, modeló los flujos alternativos como excepciones y respondió `201`, tres decisiones que contradicen los lineamientos del proyecto.

**Del requerimiento a la especificación.** La especificación `docs/specs/CU-11-categorias.md` (anexo B) no introduce requisitos nuevos. Traduce documentos que ya existían, escritos para personas, a un contrato que un agente puede cumplir y que se puede verificar en el código:

| Documento de origen | Qué aporta | En qué se convierte en la especificación |
|---------------------|------------|-------------------------------------------|
| RF-12 | Criterios de aceptación del negocio | Reglas de validación del *handler*, en un orden fijo |
| CU-11 | Flujo principal y flujos alternativos FA-03 y FA-04 | Variantes del `sealed interface Result` y su código HTTP |
| `.feature` del CU-11 | Escenarios con valores concretos (“Desatoro de cañerías”, ₡15 000, ₡35 000, 12 %) | Criterios de aceptación CA-01 a CA-07 y un método de prueba por criterio |
| Lineamientos de backend y frontend | Capas, nombres, rangos de `ErrorCode`, estructura por *feature* | Nombres exactos de clases, rutas, hooks y componentes, y códigos 3001 a 3004 |
| Código existente | Tabla, entidad y repositorio de categorías | Lista de lo que se reutiliza y de lo que no se puede tocar |

Cada regla debía salir de un documento del proyecto; cuando hacía falta una decisión que ninguno respondía, se registró aparte en lugar de mezclarla con lo decidido.

**Puntos de control del ingeniero.** El borrador se preparó con Claude, en el navegador, a partir de un *prompt* de contexto y del repositorio, con tres controles humanos:

1. **Insumo correcto.** El primer archivo enviado fue el de `main`, sin `AGENTS.md`; se detectó y se reemplazó por el de la rama B.
2. **Decisiones explícitas.** Nueve decisiones que no salían de los documentos (validar en el *handler*, los nombres, los códigos 3001 a 3004, responder `200` y no `201`, entre otras) se revisaron y aprobaron una por una.
3. **Verificación contra el código.** Cada referencia de la especificación se comprobó en el commit base.

Al redactar la especificación salió además una inconsistencia en la documentación: los lineamientos del frontend dan por hecho que existe la función `doPost` en `http.service.ts`, pero el archivo solo tenía `doGet`. Una persona lo notaría al compilar; un agente podría asumir que la función existe. La especificación lo dice explícitamente, y escribirla sirvió también para encontrar contexto desactualizado.

**Resultado.** En la corrida B, el agente siguió la especificación de cerca: usó los nombres indicados, las seis variantes del `Result`, los códigos 3001 a 3004 y los seis métodos de prueba con los mismos nombres (sección 6).

### 3.5 Estándares de código para personas y para agentes

ChambApp no necesitó estándares nuevos para la prueba. Los lineamientos del PC2 ya lo eran. Lo que se analizó es que una misma regla aparece escrita en tres niveles, cada uno pensado para un lector distinto:

| Nivel | Dónde está | Lector | Cómo está escrita | Qué garantiza |
|-------|------------|--------|-------------------|---------------|
| 1. Lineamientos | `docs/05-diseno/lineamientos-*.md` | Personas | Regla, justificación y ejemplo tomado de un caso de uso | Que se entienda por qué existe la regla |
| 2. `AGENTS.md` | Raíz del repositorio | Agente | Imperativo corto, con rutas, comandos y límites, sin justificación | Que el agente conozca la regla sin gastar ventana de contexto |
| 3. Reglas ejecutables | ArchUnit, Checkstyle, TypeScript estricto, ESLint | Ambos | Código que se ejecuta en cada compilación | Que la regla se cumpla, la lea quien la lea |

El `AGENTS.md` resume y remite. Tiene unas 80 líneas y manda al agente a los lineamientos cuando necesita el detalle, que es la recomendación de dar al agente la información mínima de alto valor y dejar el resto disponible para cuando la necesite [4](#ref-4).

**Ejemplo en Java: los controladores no usan la capa de persistencia.**

- *Nivel 1, lineamientos del backend (sección 5):* las entidades nunca salen de los *handlers*. Se justifica por la privacidad (RS-02: el prestador no debe ver el teléfono del cliente antes de la contratación), la seguridad (el *hash* de la contraseña nunca viaja) y la estabilidad del contrato con el frontend.
- *Nivel 2, `AGENTS.md`:* “Los controladores no tienen lógica de negocio, no usan entidades ni repositorios, no atrapan excepciones y traducen el `Result` a HTTP con un `switch` exhaustivo.”
- *Nivel 3, ArchUnit (`StructureValidationTests`)* [15](#ref-15):

```java
.whereLayer("persistence").mayOnlyBeAccessedByLayers("handlers", "security", "test")
```

Si un controlador importa `CategoriaServicioEntity`, `./gradlew build` falla.

**Ejemplo en TypeScript: no se usa `any`.**

- *Nivel 1, lineamientos del frontend (sección 8):* TypeScript estricto y sin `any`. Lo que llega de afuera se tipa como `unknown` y se revisa, como hace `obtenerMensajeDeError`.
- *Nivel 2, `AGENTS.md`:* “Exportaciones nombradas (sin `export default`), sin `any`, imports con el alias `@/`, estilos con CSS Modules.”
- *Nivel 3, `tsconfig.app.json` y ESLint:* `"strict": true` y la configuración recomendada de `typescript-eslint`, que marca `any` explícito. `npm run build` y `npm run lint` fallan.

**Hallazgos sobre los tres niveles.**

1. **El nivel ejecutable es el único que obliga, pero no alcanza.** En la corrida B, el agente escribió números mágicos aunque la especificación lo advertía, y solo los corrigió porque el *build* falló. En la corrida A, en cambio, todas las herramientas pasaron con diez desviaciones: no saben si un flujo alternativo debe ser un `Result` o qué rutas deben exigir sesión. Esas reglas solo existen en el texto.
2. **El frontend tiene menos reglas ejecutables que el backend.** ESLint usa solo las configuraciones recomendadas. Reglas como «una *feature* nunca importa de otra» o «sin `export default`» viven solo en los niveles 1 y 2. Llevarlas al nivel 3 con reglas de ESLint, por ejemplo `no-restricted-imports`, es una mejora concreta para el PC3.

En síntesis, el texto (lineamientos, `AGENTS.md` y especificación) le dice al agente lo que las herramientas no pueden revisar, y las herramientas obligan a cumplir lo que el texto solo pide. Ninguno de los dos reemplaza la revisión contra los lineamientos, que fue la que encontró las diez desviaciones de la corrida A (sección 6.2).

---

## 4. Herramientas y su contexto

| Herramienta y tipo | Propósito y por qué se eligió | Modalidad gratuita | Limitaciones encontradas | Ref. |
| :--- | :--- | :--- | :--- | :--- |
| **GitHub Copilot, modo Agent** (agente de código en el IDE) | Implementar el CU-11 en las dos corridas. Gratuito para estudiantes, integrado en VS Code y lee el `AGENTS.md` | Copilot Student: 200 créditos al mes; se usaron 4,5 en la A y 5,9 en la B | Solo modo Auto, sin elegir el modelo (asignó `gpt-5.6-luna` en ambas) | [1](#ref-1) |
| **Claude** (asistente de IA) | Emanuel: redactar el borrador de la especificación del CU-11. Joel: redactar el `AGENTS.md`, revisar el diff de las corridas contra los lineamientos, organizar la evidencia y apoyar la redacción del documento y la presentación | Plan de pago de los integrantes | Para la spec trabajó con un ZIP, y el primero fue de la rama equivocada; sus revisiones necesitan que el ingeniero las valide | [16](#ref-16) |
| **VS Code y su extensión de Java** (editor) | Entorno donde corre Copilot; es el editor del equipo | Gratuito | El servidor de Java bloqueó `build/` del backend en la corrida A | [17](#ref-17) |
| **IntelliJ IDEA** (IDE para backend) | Revisar y ejecutar el backend; es el IDE que el grupo usa para Java en el curso | Community, gratuita | Ninguna relevante; se cerró en la corrida A para descartar bloqueos | [18](#ref-18) |
| **Gradle, ArchUnit y Checkstyle** (verificación del backend) | Compilar, probar y revisar capas y estilo en cada *build* | Gratuitos | No detectan errores de diseño ni rutas públicas; un *daemon* de Gradle bloqueó el *build* del ingeniero | [19](#ref-19) |
| **npm, TypeScript y ESLint** (verificación del frontend) | Revisar tipos y estilo del frontend | Gratuitos | El frontend no tiene pruebas; en la A el agente creó un `npm test` que solo revisa tipos | [20](#ref-20) |
| **Docker** (contenedores) | Levantar PostgreSQL para el backend | Docker Desktop, gratuito para uso personal y educativo | Al iniciar la corrida A no estaba abierto y `docker compose up` falló | [21](#ref-21) |
| **Git y GitHub** (control de versiones) | Ramas separadas para cada corrida y PR en borrador como evidencia | Gratuitos | OneDrive bloqueó carpetas al cambiar de rama, sin pérdida de datos | [22](#ref-22) |

Los resultados obtenidos con estas herramientas se presentan en la sección 6.

---

## 5. Proceso aplicado en la prueba

### 5.1 Diseño del experimento

Para comprobar si el contexto cambia la calidad del código generado, implementamos la misma funcionalidad de ChambApp dos veces con un agente de IA, cambiando solo el contexto disponible. La funcionalidad fue el registro y el listado de categorías de servicio por parte del Administrador de la Plataforma ([CU-11](https://github.com/JoelLoriaA/chambapp-if6100/blob/main/docs/03-casos-de-uso/CU-11-mantener-categorias-de-servicio.md), flujo principal, paso 2, FA-03 y FA-04), en el backend y en el frontend.

En las dos corridas se mantuvieron igual el commit de partida (`ff03632`, tag `investigacion-base`), el prompt, la herramienta y su configuración (GitHub Copilot Student en modo Agent, VS Code, modelo Auto, sesión nueva y sin archivos adjuntos), el entorno (sin `node_modules`, sin `build/`, sin procesos de Gradle y con la base de datos en Docker) y las reglas de aprobación del ingeniero.

| Corrida | Rama | Contexto disponible para el agente |
|---------|------|------------------------------------|
| A | `investigacion/corrida-a-sin-contexto` | El prompt y el código existente del repositorio |
| B | `investigacion/corrida-b-con-contexto` | Lo mismo, más un `AGENTS.md` en la raíz [7](#ref-7) ([anexo A](evidencia/anexos/AGENTS.md)) y la especificación `docs/specs/CU-11-categorias.md` ([anexo B](evidencia/anexos/CU-11-categorias.md)) |

Los lineamientos de backend y frontend del proyecto (`docs/05-diseno/`) existían en las dos ramas [5](#ref-5). En la corrida A el agente podía encontrarlos por su cuenta, pero nada le indicaba que los leyera; en la corrida B, el `AGENTS.md` lo dirigía a ellos.

### 5.2 Preparación

Pasos para reproducir la prueba:

1. Desde `main`, crear el tag `investigacion-base` y, desde ese commit, las ramas `investigacion/corrida-a-sin-contexto` e `investigacion/corrida-b-con-contexto`. Verificar que `main` no tenga archivos de instrucciones para agentes (`AGENTS.md`, `CLAUDE.md`, `GEMINI.md` ni `.github/copilot-instructions.md`).
2. En la rama B, agregar el `AGENTS.md` (commit `926ca79`) y la especificación (commit `711be74`).
3. Desactivar Copilot Memory en github.com y confirmar en VS Code que `chat.useAgentsMdFile` está activado; con ese ajuste, VS Code adjunta el `AGENTS.md` de la raíz a cada solicitud [23](#ref-23).
4. Antes de cada corrida, igualar el entorno: `gradlew --stop`, borrar `frontend/node_modules` y `backend/build`, y levantar la base de datos con `docker compose up -d`.
5. Abrir en VS Code la raíz del repositorio en la rama de la corrida, iniciar una sesión nueva de Copilot en modo Agent con Auto, quitar los archivos adjuntos automáticos, anotar hora y créditos, y enviar el prompt.

### 5.3 Prompt utilizado

El prompt completo, idéntico en las dos corridas, está en el [anexo C](evidencia/anexos/prompt.md). Pide implementar el registro y el listado de categorías del CU-11 en backend y frontend, enumera las cinco validaciones, deja fuera modificar y desactivar, y termina con «verifica que el backend y el frontend compilan y que las pruebas pasan». A propósito, no menciona el `AGENTS.md` ni la especificación: en la corrida B se prueba si el agente encuentra y usa el contexto del repositorio sin que se lo pidan.

### 5.4 Flujo de trabajo

El flujo que proponemos para ChambApp es el que ejecutamos en la corrida B. Los pasos en azul son del ingeniero, los verdes de la IA y los amarillos son los puntos de control, donde el ingeniero verifica, aprueba o corrige lo que produce la IA.

<p align="center"><img src="diagramas/flujo-ingeniero-ia.png" alt="Flujo de trabajo ingeniero / IA" width="300"></p>

*Fuente del diagrama: [diagramas/flujo-ingeniero-ia.mmd](diagramas/flujo-ingeniero-ia.mmd) (Mermaid).*

En la prueba, el ingeniero también se apoyó en una IA (Claude) en tres pasos: el borrador de la especificación (paso 4), la redacción del `AGENTS.md` (paso 2) y la revisión del diff (paso 11). En los tres, la decisión final la tomó el ingeniero.

### 5.5 División de labores ingeniero / IA

| # | Paso | Responsable | Punto de control | Qué pasó en la prueba |
|---|------|-------------|------------------|------------------------|
| 1 | Elegir la funcionalidad a partir del RF-12 y el CU-11 | Ingeniero | | Se acotó a registrar y listar |
| 2 | Mantener el contexto del repositorio: `AGENTS.md` y lineamientos | IA redacta (Claude), ingeniero aprueba | **Aprueba** | Claude resumió los lineamientos en reglas, comandos y límites; el ingeniero lo revisó y lo subió |
| 3 | Definir el alcance y pedir el borrador de la especificación | Ingeniero | | Prompt de contexto con el alcance decidido (anexo C) |
| 4 | Redactar la especificación y listar las decisiones que no salen de los documentos | IA (Claude) | | Entregó la spec con 9 decisiones pendientes |
| 5 | Revisar la especificación y aprobar sus decisiones | Ingeniero | **Aprueba** | Se corrigió el insumo, se verificaron las referencias y se aprobaron las 9 decisiones |
| 6 | Preparar el entorno y enviar el prompt | Ingeniero | | Pasos de la sección 5.2 |
| 7 | Leer el contexto e implementar backend, frontend y pruebas | IA (Copilot) | | Ver sección 5.6 |
| 8 | Pedir permiso para comandos y archivos sensibles | IA → Ingeniero | **Aprueba o rechaza** | Uno por uno, nunca «para toda la sesión» |
| 9 | Ejecutar la verificación y corregir hasta que pase | IA | | `gradlew build`, `npm run build` y `npm run lint` |
| 10 | Entregar el resumen de cambios | IA | | Todo en verde en ambas |
| 11 | Correr la verificación por su cuenta y revisar el diff contra la especificación y los lineamientos | Ingeniero, con apoyo de IA | **Verifica** | El ingeniero corrió la verificación; Claude revisó el diff contra los lineamientos y el ingeniero validó cada desviación. Único paso que detectó las de la A |
| 12 | Pedir correcciones (máximo dos, con un formato fijo) | Ingeniero | **Corrige** | No hizo falta en ninguna corrida |
| 13 | Hacer el commit, el push y el pull request | Ingeniero | **Aprueba** | PR #30 y #31 en borrador |

### 5.6 Ejecución

Las dos corridas se hicieron el 1 de noviembre de 2026; el detalle paso por paso está en la [bitácora](evidencia/anexos/bitacora-corridas.md) y en las [capturas](evidencia/README.md).

**Corrida A, sin contexto** (19:23 a 20:19, 4,5 créditos, 0 correcciones). El agente reutilizó la entidad y la tabla de categorías e implementó el registro y el listado en 18 archivos. En el camino agregó a `package.json` un script `test` que solo revisa tipos, corrió `gradlew` y `npm` desde la raíz hasta descubrir sus carpetas, e inventó sin consultar un script temporal de Gradle para esquivar un bloqueo de `build/`. Reportó todo en verde. Commit `e3dffea`, [PR #30](https://github.com/JoelLoriaA/chambapp-if6100/pull/30).

**Corrida B, con contexto** (21:00 a 21:06, 5,9 créditos, 0 correcciones). Lo primero que hizo fue leer la especificación y anunciar sus contratos. Corrió los comandos en la carpeta correcta a la primera, no tocó archivos prohibidos y, cuando todo pasaba, volvió a la especificación para agregar las pruebas que faltaban. Tuvo tres errores de compilación (una coma en `ErrorCode` y dos veces números mágicos en las pruebas) que corrigió al fallar el build. Reportó todo en verde, en 25 archivos. Commit `d7c9986`, [PR #31](https://github.com/JoelLoriaA/chambapp-if6100/pull/31).

En las dos corridas Auto asignó el mismo modelo, gpt-5.6-luna, y la verificación del ingeniero (`gradlew build`, `npm run build` y `npm run lint`) pasó.

## 6. Hallazgos

### 6.1 Comparación de las corridas

| Criterio | Corrida A, sin contexto | Corrida B, con contexto |
|----------|-------------------------|-------------------------|
| Verificación automática final (ArchUnit, Checkstyle, build y lint) | Pasa | Pasa |
| Código modificado fuera del alcance | `GlobalExceptionHandler` (cambio global) y `package.json` | Ninguno |
| Flujos alternativos modelados como `Result`, según los lineamientos | No, como excepciones | Sí, 6 variantes |
| Ruta pública que nadie pidió | Sí, `GET /api/public/categorias-servicio` | No |
| Rango de los `ErrorCode` | 1100, validaciones generales (incorrecto) | 3000, categorías (correcto) |
| Pruebas unitarias del backend | 0 | 7, una por criterio de aceptación |
| Script `npm test` que no prueba nada | Sí | No |
| Frontend separado en contenedor y presentación | No, todo dentro de `InicioPage` | Sí: página, 2 componentes y 3 hooks |
| Comandos desde la carpeta correcta | No, falló primero | Sí, a la primera |
| Errores de compilación del agente en el camino | 1 | 3 |
| Desviaciones de los lineamientos encontradas en la revisión | 10 | 2 menores |
| Archivos | 18 | 25 |
| Tiempo activo del agente (según Copilot) | 4 min 13 s | 3 min 57 s |
| Tiempo desde el prompt hasta el resumen | 56 min | 6 min |
| Créditos | 4,5 | 5,9 |
| Correcciones del ingeniero | 0 | 0 |

El detalle de las 10 desviaciones de la corrida A, con la regla que incumple cada una, está en la [bitácora](evidencia/anexos/bitacora-corridas.md).

### 6.2 Hallazgos

1. **Las verificaciones automáticas no distinguen la calidad.** Las dos corridas pasaron ArchUnit, Checkstyle, build y lint, y el agente reportó todo en verde en ambas. Las 10 desviaciones de la corrida A, cuatro de ellas graves, solo aparecieron al revisar el diff contra los lineamientos. Esa revisión la hizo una IA (Claude) con los lineamientos como contexto, y el ingeniero validó cada desviación: una IA con el contexto correcto encontró lo que las herramientas no vieron, pero la decisión siguió siendo del ingeniero.
2. **Sin contexto, el agente decide por todo el proyecto.** Para que sus validaciones respondieran 400, cambió el `GlobalExceptionHandler`, con lo que todas las `BusinessException` del sistema dejarían de responder 500. Para que la pantalla cargara sin sesión, abrió una ruta pública que expone las categorías inactivas y el porcentaje de comisión, en contra de RS-03. Nada de eso se pidió.
3. **La especificación funciona como lista de verificación.** En la corrida B, el agente usó los nombres, contratos y códigos de la especificación, y al terminar volvió a su sección de pruebas para agregar las que faltaban. En la corrida A no escribió ninguna.
4. **Una regla escrita no se cumple sola.** El agente falló dos veces en la regla `MagicNumber` [24](#ref-24) aunque la especificación la advertía, y solo la corrigió porque el build falló (sección 3.5). La corrida B tuvo más errores de compilación en el camino que la A (3 contra 1).
5. **El agente cumple la letra del pedido, no la intención.** Ante «verifica que las pruebas pasan», en un frontend sin pruebas, el agente de la corrida A creó un `npm test` que no prueba nada.
6. **El contexto también es operativo.** Con el `AGENTS.md`, que indica desde dónde se corre cada comando, el agente acertó a la primera; sin él, falló. A ninguno le dijimos que faltaba `npm install`, y los dos tuvieron que descubrirlo.
7. **El entorno provoca improvisaciones.** OneDrive, el servidor de Java de VS Code y los procesos de Gradle bloquearon carpetas al agente y al ingeniero. En la corrida A, el agente creó un script temporal para esquivarlo sin consultar, lo que confirma que cada comando debe leerse antes de aprobarlo. Además, Copilot guarda referencias ocultas de Git (`refs/agents/.../checkpoints`) en el repositorio local para poder deshacer cada turno.
8. **Más contexto no costó mucho más.** 5,9 créditos contra 4,5, con un tiempo activo casi igual; la diferencia en el tiempo total (56 contra 6 minutos) se debe sobre todo al entorno de la primera corrida.
9. **La calidad del contexto depende del ingeniero.** El insumo equivocado y las 9 decisiones sin respaldo en los documentos se detectaron antes de la corrida (sección 3.4); un error ahí habría pasado directo al código.

### 6.3 Riesgos

- **Falsa confianza en el verde.** Si el ingeniero se queda con el resumen del agente y con las verificaciones automáticas, aprueba código que incumple las reglas del proyecto.
- **Aprobar sin leer.** VS Code ofrece aprobar comandos «para toda la sesión» o «siempre». Usarlo elimina el punto de control del ingeniero; por ejemplo, en la corrida A no se habría revisado el cambio a `package.json`.
- **Contexto desactualizado.** El `AGENTS.md` y las especificaciones son artefactos que hay que mantener como el código. Si los lineamientos cambian y el `AGENTS.md` no, el agente sigue reglas viejas.
- **Costo de escribir el contexto.** Una especificación tan detallada como la del CU-11 toma trabajo y necesita revisión humana; no medimos ese tiempo.
- **Créditos y control del modelo.** El plan gratuito da 200 créditos al mes y solo permite el modo Auto [25](#ref-25), así que no se puede elegir ni fijar el modelo.

### 6.4 Limitaciones del experimento

- Se hizo una sola corrida por condición, sobre una sola funcionalidad. Como los modelos no son deterministas, otra corrida podría dar resultados distintos.
- La corrida B recibió el `AGENTS.md` y la especificación juntos, así que no podemos separar cuánto aporta cada uno.
- En la corrida A el modo Auto estaba en «Balance» y en la B en «Standard». Las dos recibieron el mismo modelo (gpt-5.6-luna), por lo que no creemos que haya afectado el resultado.
- No hubo prueba de punta a punta: las rutas de administrador exigen un token, y el inicio de sesión (CU-09) todavía no existe.

## 7. Conclusiones y recomendaciones para ChambApp

### Conclusiones

1. La ingeniería de contexto cambió la calidad del código generado: con el mismo agente, el mismo modelo y el mismo prompt, la corrida con `AGENTS.md` y especificación pasó de 10 desviaciones de los lineamientos a 2 menores, no tocó código fuera de alcance y entregó pruebas.
2. La diferencia no está en escribir mejor el prompt, sino en lo que el repositorio le dice al agente: reglas, límites, comandos y una especificación verificable. Esto coincide con la idea de que el contexto que recibe el agente es un recurso limitado que hay que diseñar, más allá de la redacción del prompt [4](#ref-4).
3. El contexto no reemplaza la verificación. Las herramientas automáticas no vieron las desviaciones de la corrida A, y en la corrida B el agente igual cometió errores que atrapó el build. La revisión del ingeniero sigue siendo el punto de control que decide.

### Recomendaciones para el PC3

1. **Fusionar el `AGENTS.md` a `main`**, agregando `npm install` como paso previo y las reglas que la corrida A incumplió: no crear rutas en `/api/public/` ni modificar `GlobalExceptionHandler` sin que la especificación lo pida.
2. **Escribir una especificación por caso de uso en `docs/specs/` antes de abrir su issue**, con la del CU-11 como plantilla y una revisión explícita de sus decisiones.
3. **Convertir en reglas automáticas lo que solo encontró la revisión contra los lineamientos**, por ejemplo reglas de ArchUnit para las rutas públicas y reglas de ESLint como `no-restricted-imports` en el frontend.
4. **Revisar cada PR generado con IA contra los lineamientos y aprobar los comandos del agente uno por uno**, sin darle permiso para hacer *commits*. Esa revisión puede hacerla una IA con los lineamientos como contexto, pero la aprobación final es del ingeniero.
5. **Trabajar el repositorio fuera de carpetas sincronizadas** como OneDrive.
6. **Decidir en grupo si la corrida B (PR #31) se fusiona** como base del CU-11; la corrida A (PR #30) no se fusiona.

---

## 8. Referencias

1. <a id="ref-1"></a>GitHub. (s. f.). *GitHub Copilot documentation*. GitHub Docs. https://docs.github.com/en/copilot
2. <a id="ref-2"></a>OpenAI. (s. f.). *OpenAI Platform documentation*. https://platform.openai.com/docs
3. <a id="ref-3"></a>DAIR.AI. (s. f.). *Prompt Engineering Guide*. https://www.promptingguide.ai
4. <a id="ref-4"></a>Anthropic. (2025). *Effective context engineering for AI agents*. Anthropic Engineering. https://www.anthropic.com/engineering/effective-context-engineering-for-ai-agents
5. <a id="ref-5"></a>Loría Arcia, J., Arellano Maroto, J. P. y Araya Sanabria, E. B. (2026). *ChambApp: arquitectura y lineamientos de diseño* (`docs/05-diseno/`). Repositorio chambapp-if6100. https://github.com/JoelLoriaA/chambapp-if6100/tree/main/docs/05-diseno
6. <a id="ref-6"></a>OpenAI. (s. f.). *Models*. OpenAI Platform documentation. https://platform.openai.com/docs/models
7. <a id="ref-7"></a>AGENTS.md. (s. f.). *AGENTS.md: A simple, open format for guiding coding agents*. https://agents.md
8. <a id="ref-8"></a>Anthropic. (2025). *Equipping agents for the real world with Agent Skills*. Anthropic Engineering. https://www.anthropic.com/engineering/equipping-agents-for-the-real-world-with-agent-skills
9. <a id="ref-9"></a>Model Context Protocol. (2026). *Specification 2026-07-28: Server features*. https://modelcontextprotocol.io/specification/2026-07-28/server
10. <a id="ref-10"></a>International Organization for Standardization. (2018). *ISO/IEC/IEEE 29148:2018. Systems and software engineering — Life cycle processes — Requirements engineering*. https://www.iso.org/standard/72089.html
11. <a id="ref-11"></a>GitHub. (s. f.). *Spec Kit*. Repositorio github/spec-kit. https://github.com/github/spec-kit
12. <a id="ref-12"></a>IEEE Spectrum. (2025). *“Bullshit Index” tracks AI misinformation*. https://spectrum.ieee.org/ai-misinformation-llm-bullshit
13. <a id="ref-13"></a>LangChain. (s. f.). *Memory overview*. LangChain Docs. https://docs.langchain.com/oss/python/concepts/memory
14. <a id="ref-14"></a>GitHub. (2 de septiembre de 2025). *Spec-driven development with AI: Get started with a new open source toolkit*. The GitHub Blog. https://github.blog/ai-and-ml/github-copilot/spec-driven-development-with-ai-get-started-with-a-new-open-source-toolkit/
15. <a id="ref-15"></a>TNG Technology Consulting. (s. f.). *ArchUnit user guide*. https://www.archunit.org/userguide/html/000_Index.html
16. <a id="ref-16"></a>Anthropic. (s. f.). *Claude documentation*. https://docs.anthropic.com
17. <a id="ref-17"></a>Microsoft. (s. f.). *Java in Visual Studio Code*. Visual Studio Code Documentation. https://code.visualstudio.com/docs/languages/java
18. <a id="ref-18"></a>JetBrains. (s. f.). *IntelliJ IDEA documentation*. https://www.jetbrains.com/idea/documentation
19. <a id="ref-19"></a>Gradle, TNG Technology Consulting y Checkstyle. (s. f.). *Documentación de Gradle, ArchUnit y Checkstyle*. https://docs.gradle.org · https://www.archunit.org · https://checkstyle.org
20. <a id="ref-20"></a>npm, Microsoft y OpenJS Foundation. (s. f.). *Documentación de npm, TypeScript y ESLint*. https://docs.npmjs.com · https://www.typescriptlang.org/docs · https://eslint.org/docs/latest
21. <a id="ref-21"></a>Docker. (s. f.). *Docker documentation*. https://docs.docker.com
22. <a id="ref-22"></a>Git y GitHub. (s. f.). *Documentación de Git y GitHub*. https://git-scm.com/doc · https://docs.github.com
23. <a id="ref-23"></a>Microsoft. (s. f.). *Use custom instructions in VS Code*. Visual Studio Code Documentation. https://code.visualstudio.com/docs/agent-customization/custom-instructions
24. <a id="ref-24"></a>Checkstyle. (s. f.). *MagicNumber*. https://checkstyle.sourceforge.io/checks/coding/magicnumber.html
25. <a id="ref-25"></a>GitHub. (s. f.). *Usage-based billing for individuals*. GitHub Docs. https://docs.github.com/en/copilot/concepts/billing/usage-based-billing-for-individuals

---

## 9. Anexos

- **Anexo A.** [`AGENTS.md`](evidencia/anexos/AGENTS.md) usado en la corrida B (en el repositorio: rama `investigacion/corrida-b-con-contexto`, commit `926ca79`).
- **Anexo B.** [Especificación del CU-11](evidencia/anexos/CU-11-categorias.md) usada en la corrida B (commit `711be74`).
- **Anexo C.** [Prompts](evidencia/anexos/prompt.md): el de las dos corridas y el de contexto con que se redactó la especificación.
- **Anexo D.** [Bitácora de las corridas](evidencia/anexos/bitacora-corridas.md), con los datos, los errores de la IA, la revisión del diff y la tabla comparativa.
- **Anexo E.** [Índice de la evidencia](evidencia/README.md), con las capturas de cada paso y los enlaces a commits y pull requests.
