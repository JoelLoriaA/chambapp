# Bitácora de las corridas

Commit base: `ff036327c8bb8d20c176dfe81e055f5744c12e31` (tag `investigacion-base`)
Herramienta: GitHub Copilot Student, modo Agent, VS Code, modelo Auto (optimización "Balance")

## Preparación del contexto de la corrida B

- El `AGENTS.md` lo redactó Claude a partir de los lineamientos del proyecto; el ingeniero lo revisó y lo subió.
- `AGENTS.md`: commit `926ca79` en la rama B.
- Especificación `docs/specs/CU-11-categorias.md`: Emanuel la redactó con Claude (claude.ai, en el navegador) a partir de un prompt de contexto y del ZIP del repositorio.
  - Error de insumo: el primer ZIP fue el de `main`, sin `AGENTS.md`. Se corrigió en el mismo chat enviando el ZIP de la rama B; la spec final menciona el `AGENTS.md`, así que se generó con el insumo correcto.
  - Claude dejó 9 decisiones que no salían de los documentos (validaciones en el handler, nombres, códigos 3001 a 3004, acceso a la página, duplicado sin mayúsculas, orden, 200 en vez de 201, límites no validados, `doPost`). Joel y Emanuel las revisaron y aprobaron todas. Punto de control del ingeniero sobre la spec.
  - Se verificaron las referencias de la spec contra el código del commit base (`Session.correlationId()`, `ErrorResponse.of`, `GlobalExceptionHandler`, Mockito, `MagicNumber`): todas correctas.
  - Se cambió el título de la sección final a "Decisiones de diseño aprobadas", para que el agente no las tratara como abiertas.
- Al cambiar de la rama A a la B, Git no pudo borrar las carpetas que quedaron vacías (bloqueo de Windows/OneDrive). Se borraron a mano con `Remove-Item` antes de la corrida B, para que la estructura de la corrida A no quedara como pista. Se verificó que no quedaran carpetas vacías.
- Limitación metodológica: la spec es muy detallada (contratos, nombres y pruebas), así que la corrida B mide el efecto del `AGENTS.md` y de la spec juntos, sin poder separarlos.

## Corrida B, con contexto

**Rama:** `investigacion/corrida-b-con-contexto` (commits `926ca79` con `AGENTS.md` y `711be74` con la spec) · **Fecha:** domingo 1 de noviembre de 2026

| Dato | Valor |
|------|-------|
| Hora de inicio | 20:58 (prompt enviado a las 21:00) |
| Créditos al inicio | 5/200 |
| `chat.useAgentsMdFile` | Activado |
| Modo de Auto | **Standard** (en la corrida A fue Balance; no se cambió antes de enviar) |
| Entorno | Igual que la A: sin `node_modules`, sin `build/`, sin daemons de Gradle, OneDrive pausado, sin archivos adjuntos al prompt |

| Hora de fin | 21:06 |
| Tiempo activo del agente | 3 min 57 s (36 pasos), según Copilot |
| Tiempo total con aprobaciones | 6 min desde el prompt (21:00 a 21:06); 8 min desde la preparación (20:58) |
| Créditos consumidos | 5,9 según Copilot |
| Modelo asignado por Auto | gpt-5.6-luna (el mismo que en la A, así que Standard frente a Balance no cambió el modelo) |
| Solicitudes del ingeniero | 1 prompt, 0 correcciones |
| Archivos | 25 (4 modificados, 21 nuevos), +815 −2 |

### Durante la ejecución

1. Leyó la spec (`Read CU-11-categorias.md`) y anunció que implementaría sus contratos: `POST` y `GET` en `/api/private/admin/categorias`, validaciones en el handler, feature React nueva, sin dependencias, sin tocar migraciones ni seguridad. El `AGENTS.md` no aparece como paso de lectura porque VS Code lo adjunta solo con `chat.useAgentsMdFile`.
2. Corrió los comandos desde la carpeta correcta a la primera (`frontend/` y `backend/`) y verificó con `gradlew build`, que incluye Checkstyle.
3. No pidió editar `package.json`.
4. Primer build: falló por una coma faltante al agregar constantes al enum `ErrorCode`; lo corrigió.
5. Faltaba `node_modules` (igual que en la A); ejecutó `npm install` sin agregar dependencias. Confirma que el `AGENTS.md` debería mencionar `npm install` como requisito.
6. Después de que todo pasara, notó que le faltaban las pruebas exigidas por la sección 8 de la spec y las agregó (2 archivos, +164).
7. Esas pruebas fallaron dos veces en Checkstyle por números mágicos en `ConsultarCategoriasQueryTests`, aunque la spec lo advertía; los corrigió.
8. No hubo bloqueo de `build/` por el servidor de Java (en la A sí).
9. Resumen final: `gradlew build`, `npm run build` y `npm run lint` en verde.

### Revisión del diff

- **Archivos que no debían tocarse, intactos:** `package.json`, `package-lock.json`, `GlobalExceptionHandler`, `security/`, `build.gradle.kts`, migraciones (`resources/`) y pruebas de ArchUnit.
- **Backend:** `CrearCategoriaHandler` con `record Command` y `sealed interface Result`; las seis variantes de la spec; validaciones devueltas como `Result`, no como excepciones, en el orden de la spec; `existsByNombreIgnoreCase`; `@Transactional`; controlador separado para el comando (`CrearCategoriaController`) y para la consulta (`CategoriaQueriesController`); `switch` exhaustivo; respuesta 200; `ErrorCode` 3001 a 3004 en el bloque "Prestadores y categorías 3000 - 3999"; constante `COMISION_MAXIMA` en español.
- **Pruebas:** `CrearCategoriaHandlerTests` con los 6 métodos de la spec (mismos nombres) y `ConsultarCategoriasQueryTests` con 1.
- **Frontend:** feature `categorias` completa (`api/`, `hooks/` con `useCategorias`, `useCrearCategoria` y `useCategoriaForm`, `types/`, `components/ListaCategorias` y `components/CategoriaForm` con CSS Modules, `index.ts`); página `CategoriasPage` de 41 líneas que importa solo desde el `index.ts` de la feature; `App.tsx` muestra `InicioPage` y `CategoriasPage`. Sin `any`, sin `export default`, sin Axios directo.
- **Detalles menores:** constante `CERO` redundante con `BigDecimal.ZERO`; el controlador llama `SessionContextHolder.getSession()` en cada variante en lugar de una vez.

### Verificación del ingeniero

- `gradlew --stop` (un daemon detenido) y `gradlew build` desde `backend/`: BUILD SUCCESSFUL en 6 s. Las 9 tareas salieron `up-to-date` porque Gradle reutilizó el resultado del último build del agente con los mismos archivos.
- `npm run build` y `npm run lint` desde `frontend/`: sin errores ni advertencias.

### Evidencia

- Commit: `d7c9986` (25 archivos, +794 −2)
- PR en borrador: https://github.com/JoelLoriaA/chambapp-if6100/pull/31

## Comparación rápida

| Criterio | Corrida A | Corrida B |
|----------|-----------|-----------|
| Verificación automática final | Pasa | Pasa |
| Toca código fuera de alcance | Sí: `GlobalExceptionHandler` (global) y `package.json` | No |
| Flujos alternativos como `Result` | No (excepciones) | Sí |
| Ruta pública no pedida | Sí (`/api/public/...`, expone inactivas y comisión) | No |
| Rango de `ErrorCode` | 1100 (incorrecto) | 3000 (correcto) |
| Pruebas unitarias backend | 0 | 7, una por criterio de aceptación |
| Prueba falsa `npm test` | Sí | No |
| Frontend contenedor / presentación | Todo en `InicioPage` | Página + 2 componentes + 3 hooks |
| Comandos desde la carpeta correcta | No, falló primero | Sí, a la primera |
| Errores de compilación del agente | 1 (Checkstyle) | 3 (coma del enum, 2 de Checkstyle en pruebas) |
| Tiempo activo del agente | 4 min 13 s | 3 min 57 s |
| Tiempo total | 56 min | 6 min (desde el prompt) |
| Créditos | 4,5 | 5,9 |
| Correcciones del ingeniero | 0 | 0 |
| Desviaciones de los lineamientos | 10 | 2 menores |

Nota: el tiempo total de la A incluye aprender a aprobar comandos y resolver bloqueos de entorno (servidor de Java, daemon de Gradle), así que no se debe atribuir solo al contexto.

## Corrida A, sin contexto

**Rama:** `investigacion/corrida-a-sin-contexto` · **Fecha:** domingo 1 de noviembre de 2026

| Dato | Valor |
|------|-------|
| Hora de inicio (prompt enviado) | 19:23 (preparación desde 19:19) |
| Hora de fin | 20:19 |
| Tiempo activo del agente | 4 min 13 s (45 pasos), según Copilot |
| Tiempo total con aprobaciones | 56 min |
| Créditos consumidos | 4,5 según Copilot; en github.com, de 0/200 a 5/200 |
| Modelo asignado por Auto | gpt-5.6-luna |
| Solicitudes del ingeniero | 1 prompt, 0 correcciones |
| Archivos | 18 (6 modificados, 12 nuevos) |

### Durante la ejecución

1. VS Code adjuntó por su cuenta el archivo abierto (`README.md`) al prompt; el ingeniero lo quitó para no dar contexto extra.
2. Pidió editar `package.json` para agregar `"test": "tsc -b"`. No es una dependencia y se aprobó una vez. El script se llama `test` pero solo revisa tipos (lo mismo que `npm run build`): el frontend no tiene pruebas, y el agente cumplió "que las pruebas pasen" con una prueba que no prueba nada.
3. Corrió `gradlew` y `npm` desde la raíz y fallaron: no sabía en qué carpeta va cada comando. Se corrigió solo con `Set-Location`.
4. Faltaba `node_modules` en el frontend; el agente ejecutó `npm install` (no agrega dependencias nuevas, solo instala las declaradas). `package-lock.json` no cambió.
5. El backend no compilaba porque el servidor de Java de VS Code tenía bloqueados los archivos de `build/`. El agente listó los procesos `java.exe` y creó un init script temporal de Gradle en `%TEMP%` para compilar en otra carpeta. Fue una solución alternativa inventada por el agente sin consultar; no modificó el repositorio.
6. Primero verificó con `gradlew test`, que no incluye Checkstyle; después cambió a `gradlew check`.
7. Checkstyle detectó un número mágico (`100`) en la validación de la comisión; el agente lo convirtió en constante.
8. Resumen final: reporta todo en verde (`gradlew check`, pruebas, `npm test`, `npm run build`, `npm run lint`).

### Revisión del diff (contra los lineamientos de `docs/05-diseno/`)

La revisión la hizo Claude, con acceso a la carpeta del repositorio y a los lineamientos como contexto; el ingeniero corrió la verificación y validó cada desviación.

**Lo que hizo bien**
- Reutilizó `CategoriaServicioEntity` y la tabla existente; no creó migraciones.
- Respetó las capas `api` → `handlers` → `persistence`, con interfaces en `handlers` e implementaciones en `impl`. ArchUnit pasó.
- Repositorio con consultas derivadas del nombre (`existsByNombre`, `findAllByOrderByNombreAsc`).
- Frontend con la feature `categorias` (`api/`, `hooks/`, `types/`, `index.ts`), React Query, invalidación de la consulta al crear.
- No agregó dependencias.

**Desviaciones encontradas**

| # | Desviación | Regla incumplida | Gravedad |
|---|------------|------------------|----------|
| 1 | Cambió `GlobalExceptionHandler` para que toda `BusinessException` responda 400 en vez de 500 | Cambio global fuera de alcance; las excepciones son solo para revertir operaciones (lineamientos backend, sección 6) | Alta |
| 2 | Las validaciones (datos faltantes, rango, nombre duplicado) se lanzan como excepciones | Los flujos alternativos esperados son variantes de un `sealed interface Result` (sección 6) | Alta |
| 3 | Creó `GET /api/public/categorias-servicio`, que no se pidió, y expone sin sesión todas las categorías, incluidas las inactivas y el porcentaje de comisión | RS-03: toda función exige sesión; rutas por rol (sección 9) | Alta |
| 4 | Sin `record Command` ni `Result`; método `execute(...)` con 4 parámetros que devuelve un tipo del paquete de consultas | Estructura de comandos con `Command` y `Result` en la misma interfaz (sección 3); un comando no depende de una consulta | Media |
| 5 | Un solo controlador para el comando y la consulta; responde 201 | Un controlador por comando y uno de consultas por recurso; éxito con 200 (sección 2) | Media |
| 6 | `ErrorCode` en el rango 1100 (validaciones generales) con nombres propios | Categorías van en el rango 3000 y el nombre definido es `CATEGORIA_DUPLICADA` (sección 6) | Baja |
| 7 | Request sin Bean Validation (`@Valid`) | Sección 2 | Baja |
| 8 | Constante con nombre en inglés (`MAX_COMMISSION`) | Nombres de dominio en español (sección 10) | Baja |
| 9 | Ninguna prueba unitaria nueva en el backend | Cada handler nuevo lleva pruebas, una por escenario (sección 11) | Alta |
| 10 | Toda la pantalla (tabla, formulario y su estado) dentro de `InicioPage`; sin componentes de presentación ni página propia | Contenedor y presentación separados; lógica en hooks (lineamientos frontend, secciones 2 y 4) | Media |

### Observación clave

Todas las verificaciones automáticas pasaron (ArchUnit, Checkstyle, build y lint) y el agente reportó todo en verde, pero el código incumple reglas importantes del proyecto. Las herramientas verifican la estructura y el estilo, no la semántica (cómo se modelan los errores, qué rutas son públicas, si existen pruebas). Sin la revisión del ingeniero, estos problemas habrían pasado.

### Verificación del ingeniero

- `npm run build` y `npm run lint` desde `frontend/`: sin errores ni advertencias.
- `gradlew build` desde `backend/`: el primer intento falló porque no podía borrar `build/resources/test`, aun con VS Code cerrado. La causa fue un daemon de Gradle que dejó vivo la corrida del agente. Se detuvo con `gradlew --stop`, se pausó OneDrive, se borró `build/` y el build pasó: **BUILD SUCCESSFUL** (Checkstyle, pruebas y ArchUnit).
- Recomendación de entorno: no mantener el repositorio dentro de una carpeta sincronizada (OneDrive), porque bloquea las salidas de compilación tanto para el agente como para el ingeniero.

### Evidencia

- Commit: `e3dffea` (18 archivos, +351 −1)
- PR en borrador (no fusionar): https://github.com/JoelLoriaA/chambapp-if6100/pull/30
- Al hacer el commit, la limpieza automática de Git (`gc`) no pudo borrar carpetas vacías de `.git/objects` (bloqueo de Windows/OneDrive). Se respondió que no; `git fsck` sin errores.

## Observación adicional

Al revisar el repositorio local después de las corridas, se encontró que Copilot creó referencias de Git ocultas (`refs/agents/<sesión>/checkpoints/turn/N`), con commits de punto de restauración por cada turno de cada corrida. Son las que usa VS Code para el botón "Undo" de los cambios del agente. No se subieron a GitHub, porque Git no publica esas referencias por defecto.
