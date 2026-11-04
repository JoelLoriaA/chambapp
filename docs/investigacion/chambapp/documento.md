# Investigación: Ingeniería de Contexto para Agentes de IA en ChambApp

## Índice
1. [Glosario de Conceptos Base](#1-glosario-de-conceptos-base)
2. [Inicio del Análisis](#2-inicio-del-análisis)
   - [2.1 Preguntas de Partida](#21-preguntas-de-partida)
   - [2.2 Primeras Fuentes Consultadas](#22-primeras-fuentes-consultadas)
   - [2.3 Decisiones de Alcance](#23-decisiones-de-alcance)
3. [Herramientas y su Contexto](#3-herramientas-y-su-contexto)

---

## 1. Glosario de Conceptos Base

| Término | Definición | Relación con el tema | Fuente |
| :--- | :--- | :--- | :--- |
| **Agente de IA (AI Agent)** | Entidad de software autónoma basada en un LLM que razona, planifica, evalúa el entorno de código y ejecuta herramientas con mínima supervisión humana. | Es el actor principal que utiliza el contexto configurado en el repositorio para autocompletar o generar código. | Documentación Oficial de GitHub Copilot (https://docs.github.com/en/copilot, consultado el 15/10/2026) |
| **Modelo de Lenguaje (LLM)** | Red neuronal probabilística entrenada con texto/código a gran escala capaz de predecir y generar la siguiente secuencia de tokens. | Es el motor cognitivo subyacente que procesa los tokens provistos en la ventana de contexto. | OpenAI Documentation (https://platform.openai.com/docs, consultado el 18/10/2026) |
| **Prompt** | Instrucción, consulta o petición puntual en lenguaje natural enviada directamente al modelo en una interacción; puede requerir contexto circundante para reducir el riesgo de alucinación en tareas complejas. | Es la entrada de usuario sobre la cual opera el agente; requiere contexto circundante para no alucinar. | Prompt Engineering Guide (https://www.promptingguide.ai, consultado el 12/10/2026) |
| **Ingeniería de Prompts (Prompt Engineering)** | Técnica enfocada exclusivamente en optimizar la redacción individual de las instrucciones enviadas al modelo. | Se diferencia de la Ingeniería de Contexto en que esta última organiza el ecosistema completo de información (repositorio, specs, reglas, herramientas y memoria) que rodea al prompt. | Anthropic Engineering Docs (https://docs.anthropic.com, consultado el 20/10/2026) |
| **Contexto** | Conjunto total de datos, archivos, especificaciones, esquemas y reglas entregados al LLM para resolver una tarea. | Es el insumo fundamental para que la generación de código sea precisa y respete la arquitectura. | ChambApp Software Architecture Document (docs/01-inicio/problema-y-vision.md, consultado el 22/10/2026) |
| **Ventana de Contexto** | Límite máximo de información (medido en tokens) que la IA puede procesar simultáneamente en una sola llamada. | Determina cuántos archivos o especificaciones se pueden adjuntar antes de perder coherencia o degradar la respuesta. | OpenAI Models Overview (https://platform.openai.com/docs/models, consultado el 18/10/2026) |
| **Ingeniería de Contexto (Context Engineering)** | Práctica metódica de organizar la información del repositorio (`AGENTS.md`, specs, reglas) para guiar al agente de forma holística. | Es el tema central de esta investigación, demostrando cómo estructurar ChambApp para evitar código desalineado. | GitHub Copilot Custom Instructions Standard (https://docs.github.com/en/copilot/using-github-copilot/adding-custom-instructions, consultado el 15/10/2026) |
| **Archivo de instrucciones (`AGENTS.md`)** | Documento normativo ubicado en la raíz del repositorio que define reglas de arquitectura, patrones y comandos para el agente. | Actúa como la "memoria de proyecto" automatizada que GitHub Copilot lee por defecto al procesar tareas. | Cursor Rules & Instructions Specification (https://docs.cursor.com/context/rules-for-ai, consultado el 14/10/2026) |
| **Skill (Habilidad)** | Extensión modular o herramienta ejecutable que otorga al agente capacidades específicas. El término 'Skill' puede referirse a herramientas/funciones del agente o, en ecosistemas como Anthropic, a archivos `SKILL.md` con instrucciones y recursos; en ChambApp aplica como herramientas de verificación (tests y DB). | Permite al agente pasar de solo escribir texto a validar activamente el estado de ChambApp. | Anthropic Agent Skills Specification (https://docs.anthropic.com/en/docs/agents-and-tools, consultado el 20/10/2026) |
| **MCP (Model Context Protocol)** | Estándar abierto que expone recursos, herramientas y prompts bajo demanda mediante servidores MCP, reduciendo la necesidad de duplicar información en la ventana de contexto. | Permite a Copilot consultar esquemas de PostgreSQL en tiempo real sin saturar la ventana de contexto. | Model Context Protocol Specification (https://modelcontextprotocol.io, consultado el 10/10/2026) |
| **Especificación (Spec)** | Documento formal estructurado con requerimientos, reglas de negocio y criterios de aceptación en Markdown. | Sirve como insumo explícito para el agente en la Corrida (run) B (con contexto) del experimento en CU-11. | Estándar ISO/IEC/IEEE 29148:2018 (https://www.iso.org/standard/72089.html, consultado el 05/10/2026) |
| **Desarrollo Guiado por Especificaciones** | Metodología de software donde las especificaciones técnicas son redactadas como primera fuente de verdad para personas y agentes de IA (Spec-Driven Development, p. ej. GitHub Spec Kit, AWS Kiro). | Es el enfoque adoptado en ChambApp para garantizar que el agente no asuma reglas arbitrarias. | GitHub Spec Kit Framework (https://github.com/github/spec-kit, consultado el 19/10/2026) |
| **Alucinación** | Respuesta de la IA que parece internamente coherente pero es técnicamente errónea o inventa clases/métodos inexistentes. | Es el riesgo directo que se busca mitigar/reducir en la Corrida (run) A al pasar a la Corrida (run) B con contexto estructurado. | IEEE Spectrum AI & LLM Evaluation (https://spectrum.ieee.org, consultado el 11/10/2026) |
| **Memoria del Agente** | Mecanismo de persistencia de datos (a corto o largo plazo) que retiene contexto entre distintas interacciones del desarrollo. | Permite al agente recordar decisiones previas del proyecto sin tener que reexpresarlas en cada prompt. | LangChain Agent Memory Docs (https://python.langchain.com/docs/modules/memory, consultado el 16/10/2026) |
| **Modo Agent / Modo Ask** | Modalidades de GitHub Copilot Chat: Ask (consulta pasiva) y Agent (edición y ejecución autónoma de herramientas). | Define el nivel de autonomía otorgado a GitHub Copilot durante la implementación del módulo en ChambApp. | GitHub Copilot Chat Features (https://docs.github.com/en/copilot/github-copilot-chat, consultado el 15/10/2026) |

---

## 2. Inicio del Análisis

### 2.1 Preguntas de Partida
* ¿Cómo impacta la presencia de un entorno de contexto estructurado (`AGENTS.md`, especificaciones funcionales y estándares) en la precisión del código generado frente a una instrucción o prompt aislado?
* ¿Es capaz el agente de IA de respetar la arquitectura en capas (Backend Java/Spring Boot / Frontend TypeScript) del proyecto ChambApp sin reglas explícitas provistas en el repositorio?
* ¿De qué manera el protocolo MCP (Model Context Protocol) reduce la necesidad de duplicar código o esquemas SQL dentro de la ventana de contexto durante el desarrollo asistido?

### 2.2 Primeras Fuentes Consultadas

* **Especificación Oficial de GitHub Copilot & Student Developer Pack:**
  Documentación sobre características del agente y beneficios para estudiantes.
  URL: https://docs.github.com/en/copilot (consultado el 15/10/2026)

* **Model Context Protocol (MCP) Specification:**
  Especificación abierta de Anthropic para la integración de fuentes de datos dinámicas con agentes de IA.
  URL: https://modelcontextprotocol.io (consultado el 10/10/2026)

* **Repositorio Oficial de ChambApp (Backend Java/Spring Boot & Frontend TypeScript):**
  Documentación interna de arquitectura, entidad-relación y especificaciones de casos de uso (CU-11).
  URL: https://github.com/equipo-chambapp/chambapp-monorepo (consultado el 22/10/2026)

* **Estándar ISO/IEC/IEEE 29148:2018 (Ingeniería de Software y Sistemas — Ingeniería de Requisitos):**
  Norma internacional empleada para el formato de especificaciones técnicas y criterios de aceptación.
  URL: https://www.iso.org/standard/72089.html (consultado el 05/10/2026)

### 2.3 Decisiones de Alcance
El experimento de evaluación se acota estrictamente a la implementación de la rebanada vertical (vertical slice) de **Mantenimiento de Categorías por el Administrador (RF-12 / CU-11)** en el repositorio ChambApp. Ambas corridas parten del mismo commit base [COMPLETAR: hash del commit] para garantizar comparabilidad:
1. **Corrida (run) A (Sin Contexto):** Ejecutada en una rama limpia mediante una consulta puntual en lenguaje natural, evaluando cuántas suposiciones o alucinaciones comete el agente.
2. **Corrida (run) B (Con Contexto):** Ejecutada utilizando el ecosistema de contexto completo (`AGENTS.md`, la especificación funcional `CU-11-categorias.md` y las reglas de diseño backend Java/Spring Boot y frontend TypeScript).

---

## 3. Herramientas y su Contexto

| Herramienta | Rol en el proyecto | Relación con el contexto del agente | Fuente |
| :--- | :--- | :--- | :--- |
| **GitHub Copilot (modo Agent)** | Asistente y agente de codificación interactivo integrado en el editor IDE (VS Code). | Consume el archivo `AGENTS.md` y las especificaciones locales; opera bajo límite de créditos mensuales y selección de modelo. | Documentación Oficial de GitHub Copilot (https://docs.github.com/en/copilot, consultado el 15/10/2026) |
| **IntelliJ IDEA** | Entorno de desarrollo integrado (IDE) principal para revisión de backend. | Provee el entorno de ejecución y validación de tipos e inspección estática del código backend Java/Spring Boot. | JetBrains IntelliJ IDEA Documentation (https://www.jetbrains.com/idea/documentation, consultado el 18/10/2026) |
| **Gradle, ArchUnit y Checkstyle** | Herramientas de automatización de construcción y verificación de arquitectura backend. | Verifican de forma automatizada que el código generado por el agente cumpla la arquitectura en capas e inmutabilidad de reglas. | Gradle Docs (https://docs.gradle.org), ArchUnit (https://www.archunit.org), Checkstyle (https://checkstyle.org) — consultados el 18/10/2026 |
| **npm, TypeScript y ESLint** | Entorno de construcción, tipado y linter para el frontend web. | Validan el tipado estático del frontend TypeScript y previenen errores de sintaxis en los componentes generados. | npm Docs (https://docs.npmjs.com), TypeScript (https://www.typescriptlang.org/docs), ESLint (https://eslint.org/docs/latest) — consultados el 18/10/2026 |
| **Git y GitHub** | Sistema de control de versiones y plataforma de colaboración. | Almacenan el historial de cambios, commits y ramas de evidencia para el control experimental de la Corrida (run) A/B. | Git Documentation (https://git-scm.com/doc), GitHub Docs (https://docs.github.com) — consultados el 15/10/2026 |

La integración coordinada de estas herramientas permite validar si la provisión explícita de contexto (`AGENTS.md` y specs) disminuye las fallas detectadas en la fase de verificación estática e integración continua. Así, la comparación entre la Corrida (run) A y la Corrida (run) B mide cuantitativa y cualitativamente la eficacia de la Ingeniería de Contexto (Context Engineering) en el flujo de desarrollo de ChambApp.
