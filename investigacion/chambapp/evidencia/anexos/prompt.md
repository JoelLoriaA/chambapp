# Prompts usados en la prueba

## Prompt de las corridas A y B

Se envió exactamente el mismo texto en las dos corridas, en una sesión nueva de GitHub Copilot (modo Agent, modelo Auto), sin archivos adjuntos. A propósito no menciona el `AGENTS.md` ni la especificación: en la corrida B el agente tenía que encontrarlos por su cuenta en el repositorio.

```text
Implementa en ChambApp el registro y el listado de categorías de servicio para el
Administrador de la Plataforma (caso de uso CU-11), en el backend y en el frontend.

El Administrador debe poder ver la lista de todas las categorías con su nombre, tarifa
mínima, tarifa máxima, porcentaje de comisión y estado, y crear una categoría nueva
indicando esos cuatro datos. La categoría nueva queda activa.

No se debe guardar una categoría si falta algún dato, si la tarifa mínima no es mayor
que cero, si la tarifa máxima es menor que la mínima, si la comisión no está entre 0 y
100, o si ya existe otra categoría con el mismo nombre. En cada caso se informa cuál
es el problema.

Modificar y desactivar categorías queda fuera de esta tarea. Al terminar, verifica que
el backend y el frontend compilan y que las pruebas pasan.
```

Formato acordado para las correcciones, si hubieran hecho falta (máximo dos por corrida; no se usó ninguna):

```text
La verificación falla con este error: <error>. Corrígelo.
```

## Prompt de contexto para redactar la especificación

Se envió a Claude (claude.ai, en el navegador) junto con el ZIP de la rama `investigacion/corrida-b-con-contexto`. El primer envío llevó por error el ZIP de `main`; se corrigió en el mismo chat enviando el ZIP correcto.

```text
Te adjunto el ZIP del repositorio de ChambApp (rama `investigacion/corrida-b-con-contexto`). Es el proyecto del curso IF-6100 (Análisis y Diseño de Software, UCR): un monolito en capas con backend en Spring Boot 4.1 / Java 26 y frontend en React 19 / TypeScript.

## Contexto

Estamos haciendo un trabajo de investigación sobre ingeniería de contexto para agentes de IA. Vamos a pedirle a GitHub Copilot (modo agente) que implemente una funcionalidad dos veces: una sin contexto y otra con contexto. El contexto de la segunda corrida es el `AGENTS.md` de la raíz, que ya existe, y una **especificación** que necesito que me ayudes a redactar.

Esa especificación la va a leer un agente de IA, no una persona. Tiene que ser concreta, verificable y sin ambigüedades: cada regla debe poder comprobarse en el código o con una prueba.

## Antes de redactar, lee del ZIP

1. `AGENTS.md`
2. `docs/03-casos-de-uso/CU-11-mantener-categorias-de-servicio.md`
3. `docs/02-requerimientos/funcionales/RF-12-mantener-categorias-de-servicio.md`
4. `docs/04-pruebas/CU-11-mantener-categorias-de-servicio.feature`
5. `docs/05-diseno/lineamientos-backend.md` y `docs/05-diseno/lineamientos-frontend.md`
6. Lo que ya existe: `backend/src/main/java/cr/ac/ucr/chambapp/persistence/model/CategoriaServicioEntity.java`, `persistence/repositories/CategoriaServicioRepository.java`, `exception/ErrorCode.java`, `api/controllers/SaludController.java`, los changesets en `backend/src/main/resources/db/changelog/` y la feature `frontend/src/features/salud/`.

## Alcance (decidido, no lo cambies)

- **Incluye:** flujo principal del CU-11 (crear categoría), el paso 2 (listar todas las categorías con su estado), FA-03 (datos inválidos) y FA-04 (nombre duplicado).
- **Excluye:** FA-01 (modificar), FA-02 (desactivar) y FA-05 (cancelar).
- La tabla `categoria_servicio`, la entidad y el repositorio ya existen. **No se crea ninguna migración nueva** y la entidad solo se modifica si hace falta algo mínimo; si es así, dilo explícitamente.
- No existe todavía el inicio de sesión (CU-09). Las rutas `/api/private/admin/**` exigen un token de Administrador que hoy no se puede obtener desde la aplicación. Por eso la verificación es con pruebas unitarias de los handlers, las reglas de ArchUnit y Checkstyle (`gradlew build`) y `npm run build` y `npm run lint` en el frontend. La prueba manual de punta a punta queda fuera y se debe indicar como limitación.

## Estructura de la especificación

Un solo archivo Markdown, `docs/specs/CU-11-categorias.md`, con estas secciones:

1. **Objetivo:** una o dos oraciones.
2. **Origen:** enlaces relativos al CU-11, al RF-12 y al `.feature`.
3. **Alcance:** qué incluye y qué no.
4. **Lo que ya existe y debe reutilizarse:** con la ruta de cada archivo.
5. **Backend:** por cada operación (crear y listar): ruta y método HTTP, nombre del handler o query y su componente (`categorias`), campos del Request con sus validaciones, variantes del `Result`, código HTTP de cada variante, campos del Response y los `ErrorCode` nuevos con su número dentro del rango que indican los lineamientos.
6. **Frontend:** feature, servicio, hooks, página y componentes con sus nombres, qué muestra la pantalla y cómo muestra los errores del backend. Indica también cómo se llega a la página, considerando que todavía no hay enrutador.
7. **Criterios de aceptación:** numerados, en formato "Dado / Cuando / Entonces", con los mismos valores de ejemplo del `.feature` (por ejemplo, "Desatoro de cañerías", ₡15 000, ₡35 000, 12 %).
8. **Pruebas requeridas:** qué clases de prueba y qué escenarios, uno por criterio de aceptación.
9. **Verificación:** los comandos exactos y desde qué carpeta.
10. **Fuera de alcance y limitaciones.**

## Reglas para redactar

- Usa los nombres y convenciones de los lineamientos; no inventes otros. Si los lineamientos ya dan un nombre (por ejemplo, un `ErrorCode`), úsalo tal cual.
- No escribas la implementación. Solo la especificación: nombres, contratos, reglas y criterios. Como mucho, firmas cortas de ejemplo.
- Cada regla debe salir del CU-11, del RF-12, del `.feature` o de los lineamientos. Si tienes que tomar una decisión que no está en esos documentos, ponla en una sección final llamada "Decisiones pendientes de aprobación" para que yo la revise; no la metas como si ya estuviera decidida.
- Escribe en español, con comas en lugar de guiones largos, y sin comentarios sobre cómo fue redactado el documento.

Al final, dame el archivo completo para descargar y una lista corta de las decisiones pendientes.
```
