# Evidencia de la demostración

Evidencia de las dos corridas del experimento descrito en la sección 5 del [documento de investigación](../investigacion.md).

## Repositorio y artefactos

> **Nota:** los hashes de commit y los *pull requests* #30 y #31 citados en esta evidencia pertenecen al repositorio original del curso (`chambapp-if6100`). Esta copia tiene el historial reescrito para quitar datos personales, por lo que esos hashes y *pull requests* no existen aquí.

| Artefacto | Enlace |
|-----------|--------|
| Repositorio | https://github.com/JoelLoriaA/chambapp-if6100 |
| Commit base de ambas corridas | `ff03632` (tag `investigacion-base`) |
| Corrida A, sin contexto: rama | `investigacion/corrida-a-sin-contexto` |
| Corrida A: commit | `e3dffea` |
| Corrida A: *pull request* (borrador, no se fusiona) | https://github.com/JoelLoriaA/chambapp-if6100/pull/30 |
| Corrida B, con contexto: rama | `investigacion/corrida-b-con-contexto` |
| Corrida B: `AGENTS.md` | commit `926ca79` |
| Corrida B: especificación `docs/specs/CU-11-categorias.md` | commit `711be74` |
| Corrida B: commit del código | `d7c9986` |
| Corrida B: *pull request* (borrador) | https://github.com/JoelLoriaA/chambapp-if6100/pull/31 |

## Anexos

| Archivo | Contenido |
|---------|-----------|
| [anexos/bitacora-corridas.md](anexos/bitacora-corridas.md) | Bitácora completa: datos de cada corrida, pasos del agente, errores detectados, revisión del diff y tabla comparativa |
| [anexos/AGENTS.md](anexos/AGENTS.md) | Archivo de instrucciones usado en la corrida B |
| [anexos/CU-11-categorias.md](anexos/CU-11-categorias.md) | Especificación usada en la corrida B |
| [anexos/prompt.md](anexos/prompt.md) | Prompt idéntico de ambas corridas y prompt de contexto con que se redactó la especificación |

## Capturas

### Corrida A, sin contexto (1 de noviembre, 19:23 a 20:19)

| Captura | Qué muestra |
|---------|-------------|
| [02](corrida-a/02-auto-balance.png) | Modelo en modo Auto, optimización Balance |
| [03](corrida-a/03-prompt-enviado.png) | Prompt sin archivos adjuntos |
| [04](corrida-a/04-confirmacion-package-json.png) | El agente pide editar `package.json` |
| [06](corrida-a/06-verificacion-gradlew-test.png) | Verifica con `gradlew test`, sin Checkstyle |
| [07](corrida-a/07-comandos-desde-la-raiz-fallan.png) | Los comandos fallan por correrse desde la raíz |
| [08](corrida-a/08-eslint-no-reconocido.png) | Falta `node_modules` en el frontend |
| [09](corrida-a/09-npm-install.png) | Propone `npm install` y `gradlew clean test` |
| [10](corrida-a/10-busca-procesos-java.png) | Investiga el bloqueo de `build/` listando procesos Java |
| [11](corrida-a/11-init-script-temporal.png) | Solución alternativa: init script temporal de Gradle |
| [13](corrida-a/13-checkstyle-numero-magico.png) | Checkstyle detecta un número mágico y el agente lo corrige |
| [14](corrida-a/14-resumen-final-backend.png) | Resumen final del agente: backend |
| [15](corrida-a/15-resumen-final-frontend.png) | Resumen final del agente: frontend y verificación en verde |
| [16](corrida-a/16-modelo-y-creditos.png) | Modelo asignado (gpt-5.6-luna) y 4,5 créditos |
| [18](corrida-a/18-ingeniero-build-bloqueado.png) | Verificación del ingeniero: `build/` bloqueado por un daemon de Gradle |
| [19](corrida-a/19-ingeniero-frontend-build-lint.png) | Verificación del ingeniero: `npm run build` y `npm run lint` |
| [20](corrida-a/20-ingeniero-build-exitoso.png) | Verificación del ingeniero: BUILD SUCCESSFUL |

### Corrida B, con contexto (1 de noviembre, 21:00 a 21:06)

| Captura | Qué muestra |
|---------|-------------|
| [03](corrida-b/03-prompt-auto-standard.png) | Mismo prompt, modo Auto (optimización Standard) |
| [04](corrida-b/04-lee-spec-y-verifica-frontend.png) | Lee `CU-11-categorias.md` y verifica desde `frontend/` a la primera |
| [05](corrida-b/05-verifica-backend.png) | Verifica desde `backend/` con `gradlew build` |
| [06](corrida-b/06-coma-enum-y-npm-install.png) | Corrige una coma faltante en `ErrorCode` e instala dependencias |
| [07](corrida-b/07-agrega-pruebas-de-la-spec.png) | Agrega las pruebas exigidas por la especificación |
| [08](corrida-b/08-checkstyle-pruebas.png) | Checkstyle detecta números mágicos en las pruebas |
| [09](corrida-b/09-segunda-correccion-pruebas.png) | Segunda corrección de las pruebas |
| [10](corrida-b/10-resumen-final-modelo-creditos.png) | Resumen final, modelo (gpt-5.6-luna) y 5,9 créditos |
| [11](corrida-b/11-ingeniero-build-exitoso.png) | Verificación del ingeniero: BUILD SUCCESSFUL |
| [12](corrida-b/12-ingeniero-frontend-build-lint.png) | Verificación del ingeniero: `npm run build` y `npm run lint` |
