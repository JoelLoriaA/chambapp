# AGENTS.md

Instrucciones para agentes de IA que trabajan en este repositorio. Las reglas completas, con su justificación y ejemplos, están en `docs/`; este archivo resume lo que el agente debe cumplir y dónde encontrar el detalle.

## Proyecto

ChambApp es una plataforma de intermediación para servicios informales en Costa Rica (limpieza de tanques sépticos, fletes y reparaciones de urgencia). Es un monolito en capas:

| Parte | Tecnología | Carpeta |
|-------|------------|---------|
| Backend | Java 26, Spring Boot 4.1, Gradle (wrapper), JPA, Liquibase | `backend/` |
| Frontend | React 19, TypeScript estricto, Vite, Axios, TanStack React Query | `frontend/` |
| Base de datos | PostgreSQL 16 en Docker | `docker-compose.yml` en la raíz |

## Antes de escribir código

1. Lea la especificación de la funcionalidad en `docs/specs/`. Si la tarea no tiene especificación, o la especificación no responde una duda, pregunte antes de suponer.
2. Ubique el caso de uso (`docs/03-casos-de-uso/CU-XX-*.md`) y el requerimiento (`docs/02-requerimientos/funcionales/RF-XX-*.md`) que la especificación menciona. Los flujos alternativos del caso de uso son los resultados que el código debe manejar.
3. Lea los lineamientos de la capa que va a tocar:
   - Backend: `docs/05-diseno/lineamientos-backend.md`
   - Frontend: `docs/05-diseno/lineamientos-frontend.md`
   - Base de datos: `docs/05-diseno/lineamientos-base-de-datos.md`
4. Tome como modelo el código que ya existe: `SaludController` y `ConsultarSaludQuery` en el backend, y la *feature* `salud` en el frontend.

## Reglas del backend

- Paquetes por capa técnica: `api` → `handlers` → `persistence`. Ninguna capa se salta a otra.
- Cada caso de uso es **un comando o una consulta, nunca ambos**:
  - Comando: interfaz `handlers.commands.<componente>.<Accion>Handler` con `record Command` y `sealed interface Result` en el mismo archivo; implementación `<Accion>HandlerImpl` en `.impl`, con `@Component` y `@Transactional`.
  - Consulta: interfaz `handlers.queries.<componente>.Consultar<Objeto>Query`; implementación `...QueryImpl` con `@Transactional(readOnly = true)`.
- No existe capa `service`. La implementación del *handler* es la lógica de negocio.
- Los controladores no tienen lógica de negocio, no usan entidades ni repositorios, no atrapan excepciones y traducen el `Result` a HTTP con un `switch` exhaustivo.
- Los flujos alternativos esperados son variantes del `Result` (respuesta `400` con un `ErrorCode`), nunca excepciones ni `null`. `BusinessException` es solo para revertir una operación en curso.
- Las entidades nunca salen de los *handlers*: entrada en `api.request` (`record` con Bean Validation), salida en `api.responses` (`record`).
- Rutas: `/api/private/<rol>/<recurso>` con rol `cliente`, `prestador` o `admin`; recurso en plural y minúsculas. El usuario actual se obtiene de `SessionContextHolder.getSession()`.
- Cambios de esquema: un **nuevo** *changeset* SQL numerado, registrado en `db.changelog-master.xml`. Nunca edite un *changeset* existente.
- Nombres de dominio en español; sufijos técnicos en inglés (`Controller`, `Handler`, `Query`, `Entity`, `Repository`, `Request`, `Response`).
- Montos en `BigDecimal`, identificadores `UUID`, inyección por constructor.

## Reglas del frontend

- Código por *feature* en `frontend/src/features/<feature>/` con `api/`, `hooks/`, `types/`, `components/` e `index.ts`. Desde fuera solo se importa el `index.ts`; una *feature* nunca importa de otra.
- Flujo de datos: componente → hook de React Query → `<feature>.service.ts` → `services/http.service.ts`. Ningún componente llama a Axios directamente.
- Los datos del servidor viven en React Query, nunca copiados a `useState`.
- Páginas en `pages/<Nombre>Page/` como contenedores; los componentes de presentación reciben todo por *props*.
- Los tipos de respuesta tienen los mismos campos que el DTO del backend.
- Exportaciones nombradas (sin `export default`), sin `any`, imports con el alias `@/`, estilos con CSS Modules.

## Verificación obligatoria

Una tarea no está terminada hasta que estos comandos terminan sin errores:

```bash
# desde backend/ (Checkstyle, pruebas unitarias y reglas de arquitectura con ArchUnit)
./gradlew build

# desde frontend/
npm run build
npm run lint
```

En Windows con PowerShell, el comando del backend es `.\gradlew.bat build`.

- Si ArchUnit o Checkstyle fallan, corrija el código; no desactive ni modifique las reglas.
- Cada *handler* nuevo lleva pruebas unitarias con JUnit 5 y Mockito, una por escenario del caso de uso, en `backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/`.

## Límites

- No modifique `StructureValidationTests`, `ArchUnitFacadeConstrains`, la configuración de Checkstyle (`backend/config/`), `build.gradle.kts`, `package.json` ni `WebSecurityConfig`, salvo que la especificación lo pida.
- No agregue dependencias nuevas.
- No lea ni modifique `.env` ni `.env.local`, y no escriba credenciales en el código.
- No haga *commits* ni *push*. El ingeniero revisa el cambio y decide qué se integra.
- Limítese al alcance de la especificación. Si encuentra algo fuera de alcance que debería corregirse, menciónelo al final en lugar de cambiarlo.

## Al terminar

Entregue un resumen con:
1. Los archivos creados y modificados.
2. El resultado de los comandos de verificación.
3. Las decisiones que tomó y que no estaban en la especificación.
