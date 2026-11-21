# Guía para trabajar un caso de uso con Spec Kit

Cada caso de uso (CU) se construye a partir de una especificación escrita antes del código. Esta guía es el estándar del equipo: todos siguen los mismos pasos, los mismos nombres y el mismo prompt.

Las reglas del proyecto están en [`.specify/memory/constitution.md`](../.specify/memory/constitution.md) y en [`AGENTS.md`](../AGENTS.md). Las decisiones del grupo están en el issue #34.

## Qué hay en esta carpeta

Una subcarpeta por CU, con el número de su issue:

```text
specs/
├── 011-publish-request/
│   ├── spec.md        # Qué se hace y por qué (sin tecnología)
│   ├── plan.md        # Cómo se construye: clases, rutas, pantallas
│   ├── data-model.md  # Tablas, entidades y contratos
│   └── tasks.md       # Tareas en orden, con responsable
└── 019-login/
```

No se crean a mano: los comandos de Spec Kit las generan. Solo los CU llevan spec; los cambios que no son un CU (renombres, configuración, documentos) se hacen directamente con su issue.

## Flujo en 7 pasos

### 1. Crear la rama

Desde la raíz del repositorio:

```powershell
git checkout main
git pull
git checkout -b feature/CU-XX-nombre-en-ingles
```

Si el CU usa algo que todavía está en otra rama (por ejemplo, la tabla `user_accounts` del CU-09), se trae esa rama:

```powershell
git merge --no-edit origin/<rama-que-necesita>
```

### 2. Escribir la spec, el plan y las tareas

Un chat nuevo del agente por cada CU:

- **Claude Code:** modelo Sonnet.
- **GitHub Copilot:** modo Agent en VS Code.

Se pega esta plantilla, llenando lo que está entre `< >`:

```text
/speckit-specify CU-<XX> <nombre> (issue #<NN>, feature <NN>, nombre corto "<nombre-en-ingles>").
Fuentes: el CU, su RF y su .feature. Decisiones del grupo en el issue #34.
<Dependencias: qué tablas, rutas o CU de otros reutiliza>.
Changesets nombrados <NNN>-01-..., <NNN>-02-....
Después, en la misma corrida, generá plan.md y data-model.md (sin research.md, contracts ni quickstart.md)
y tasks.md, todo a nombre de <responsable>.
Código en inglés; tomá como modelo specs/019-login y specs/011-publish-request.
Si algo no está en los documentos, marcalo como pregunta y no lo decidas.
Reportame solo las preguntas y las decisiones que tomaste.
```

### 3. Responder las preguntas

- **Preguntas de producto** (reglas del negocio): se consultan con el grupo.
- **Preguntas técnicas:** se resuelven siguiendo el modelo de los CU ya hechos.

Si una respuesta cambia el CU, se agrega también al documento del CU, a su RF y a su `.feature`, para que digan lo mismo.

### 4. Guardar la spec

```powershell
git add specs docs
git commit -m "docs: add CU-XX spec, plan and tasks"
git push -u origin feature/CU-XX-nombre-en-ingles
```

### 5. Implementar

```text
/speckit-implement Implementá las tareas de tasks.md. Pedime aprobación para cada comando y no hagas commits.
Al terminar reportame el resultado de ./gradlew build, npm run build y npm run lint,
y las decisiones que no estaban en el plan.
```

Los comandos del agente se aprueban uno por uno. No se usa "aprobar para toda la sesión".

### 6. Probar

```powershell
docker compose up -d
cd backend
.\gradlew.bat bootRun
```

Se ejecutan los escenarios del `.feature` contra la aplicación levantada. Se anota cuáles pasaron y cuáles no, con evidencia, para `docs/08-resultados-de-pruebas/resultados-pruebas.md`.

### 7. Commit y pull request

```powershell
git add backend frontend specs docs
git commit -m "feat: <qué hace el CU en inglés> (CU-XX)"
git push
```

El pull request se abre con la plantilla, cita el issue (`Closes #NN`) y llena la sección de uso de IA. Lo aprueba otro integrante y lo fusiona quien lo abrió:

- **Squash and merge** si el PR es de una sola persona.
- **Create a merge commit** si trabajaron varias, para que se vean los commits de todos.

Al cerrarse el issue, la tarjeta del tablero pasa sola a Hecho.

## Convenciones

| Elemento | Convención | Ejemplo |
| --- | --- | --- |
| Rama | `feature/CU-XX-nombre-en-ingles` | `feature/CU-01-publish-request` |
| Carpeta de la spec | `specs/<NNN>-<nombre>/` con el número del issue | `specs/011-publish-request/` |
| Changeset | `<NNN>-<orden>-<descripción>.sql` con el número del issue | `011-02-create-service-requests-table.sql` |
| Commits | Conventional Commits en inglés | `feat: add login endpoint with account lockout (CU-09)` |
| Código | Inglés | `CreateServiceRequestHandler` |
| Pantallas y documentos | Español | "Publicar solicitud" |

Las tablas nuevas de cada CU se definen en su `data-model.md`, y se reúnen en el modelo entidad-relación (`docs/05-diseno/diagramas/modelo-er.mmd`).

## Reglas

- Nunca se trabaja directo en `main`.
- El agente no hace commits ni push.
- Se lee lo que cambió antes de cada commit.
- Si el agente propone valores temporales, tocar archivos de otro CU o saltarse una regla de la constitución, se le dice que no.
