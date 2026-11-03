# Investigación: Ingeniería de Contexto para Agentes de IA en ChambApp

## 1. Glosario de Conceptos Base

* **Agente de IA (AI Agent):** Entidad de software autónoma basada en un modelo de lenguaje (LLM) que puede razonar sobre una tarea, evaluar el estado de un repositorio, interactuar con herramientas del sistema y completar flujos de trabajo de desarrollo con mínima intervención humana.
* **Contexto (Context):** Conjunto total de datos e información relevante (código fuente, reglas de arquitectura, especificaciones y estándares) que se provee a la IA en una solicitud concreta para guiar su respuesta.
* **Ventana de Contexto (Context Window):** Límite máximo de información (medido en tokens) que el modelo de lenguaje puede procesar en una sola interacción.
* **Prompt:** Instrucción o consulta en lenguaje natural enviada al modelo para solicitar una acción o generación de código.
* **Ingeniería de Contexto (Context Engineering):** Práctica estructurada de organizar y filtrar la información del repositorio (mediante archivos como `AGENTS.md`, specs y guías de estilo) para alimentar automáticamente al agente. Se diferencia de la *ingeniería de prompts* en que esta última solo busca redactar una pregunta efectiva, mientras que la ingeniería de contexto diseña el entorno de conocimiento completo del sistema.
* **Skill (Habilidad/Capacidad):** Extensión modular reutilizable que le otorga a un agente capacidades específicas para ejecutar herramientas o interactuar con el entorno (ej. ejecutar tests, consultar bases de datos).
* **MCP (Model Context Protocol):** Protocolo abierto que estandariza la conexión segura entre agentes de IA y fuentes de datos externas, IDEs o servicios del sistema.
* **Especificación (Spec):** Documento formal estructurado que define requerimientos, reglas de diseño y criterios de aceptación, sirviendo de insumo inequívoco tanto para ingenieros como para agentes de IA.
* **Alucinación (Hallucination):** Respuesta generada por la IA que parece coherente pero es técnicamente incorrecta o inventa clases, métodos o sintaxis inexistentes en el proyecto.

---

## 2. Punto de Partida del Análisis

### Preguntas planteadas
* ¿Cómo impacta la presencia de un entorno de contexto estructurado (`AGENTS.md`, especificaciones funcionales y estándares) en la precisión del código generado frente a una instrucción o prompt aislado?
* ¿Es capaz el agente de respetar la arquitectura en capas del proyecto ChambApp sin reglas explícitas provistas en el repositorio?

### Fuentes consultadas
* Documentación oficial de GitHub Copilot y GitHub Education.
* Especificaciones técnicas del protocolo MCP (Model Context Protocol).
* Documentación de arquitectura y lineamientos de backend (Java) y frontend (TypeScript) de ChambApp.

### Delimitación del alcance
El experimento se acotó a la implementación del **Mantenimiento de Categorías por el Administrador** (RF-12 / CU-11), ejecutando dos corridas comparativas:
1. **Corrida A (Sin contexto):** Asistida únicamente por un prompt en lenguaje natural sobre una rama limpia.
2. **Corrida B (Con contexto):** Guiada por los archivos de contexto (`AGENTS.md`, especificaciones funcionales `CU-11-categorias.md` y estándares Java/TS).

---

## 3. Herramientas y su Contexto

### GitHub Copilot (vía GitHub Education)
* **Propósito:** Asistente y agente de codificación integrado en el entorno de desarrollo.
* **Tipo:** Agente interactivo / Autocompletado inteligente de código.
* **Modalidad utilizada:** Cuota gratuita estudiantil mediante *GitHub Student Developer Pack*.
* **Limitaciones encontradas:** Tamaño finito de la ventana de contexto y propensión a alucinar si los archivos abiertos en el editor o del repositorio no delimitan estrictamente la arquitectura.
* **Justificación:** Herramienta estándar de la industria, integrada de forma fluida con el flujo de trabajo de Git y Pull Requests del equipo.

---

## 4. Protocolo MCP (Model Context Protocol)

### Concepto
El **Model Context Protocol (MCP)** es un estándar abierto que actúa como puente unificado entre los agentes de IA y las fuentes de datos o herramientas del sistema. En lugar de copiar y pegar esquemas manualmente en los prompts, MCP permite al agente realizar consultas dinámicas en tiempo real.

### Ejemplo aplicado a ChambApp
En la funcionalidad de *Mantenimiento de Categorías*, un servidor MCP conectado a la base de datos de desarrollo permite que GitHub Copilot consulte en tiempo real la estructura de la tabla `categoria_servicio` o verifique restricciones de tarifas mínimas/máximas directamente en el entorno, sin necesidad de saturar la ventana de contexto con volcados de archivos SQL o scripts de migración.
