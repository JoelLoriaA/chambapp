# Traspaso backend → frontend — CU-10 Verificar prestador (`020-verify-provider`)

Documento de trazabilidad para quien continúe con el frontend. Todo lo que sigue está en el repositorio
y verificado con `.\gradlew.bat clean build` (277 pruebas, Checkstyle y ArchUnit en verde).

- Spec: `specs/020-verify-provider/spec.md`
- Plan: `specs/020-verify-provider/plan.md`
- Modelo de datos: `specs/020-verify-provider/data-model.md`
- Tareas: `specs/020-verify-provider/tasks.md` (hechas: T001–T022 y T023; pendientes: T024–T025 y T026–T040)

---

## 1. Estado del backend

| Tarea | Estado |
| --- | --- |
| T001–T002 changeset `020-01` | Hecha — `db/changelog/020-01-add-verification-decision-columns.sql` y su `<changeSet id="020-01">` en `db.changelog-master.xml` |
| T003 códigos `8001`, `8002` | Hecha — `ErrorCode.java`, bloque `// Provider verification 8000 - 8999` |
| T004 entidad con la decisión | Hecha — `ProviderProfileEntity` (`decidedAt`, `decidedBy`, `isPendingVerification()`, `approve`, `reject`, `formattedIdentificationNumber()`) |
| T005 repositorio | Hecha — `findWithLockById` (`PESSIMISTIC_WRITE`) y `findPendingForVerification()` |
| T010–T014 consultas + controladores | Hecha |
| T015–T020 comandos + controladores | Hecha |
| T021–T022 pruebas de los comandos | Hecha — 4 + 10 pruebas; 3 + 3 pruebas de las consultas |
| T023 `gradlew build` | Hecha — BUILD SUCCESSFUL, 277 pruebas, 0 fallos |
| T024 verificación del esquema en la base | **Pendiente** — requiere Docker arriba (`docker compose up -d`) |
| T025 recorrido manual del `.feature` | **Pendiente** — requiere un perfil `PENDING_VERIFICATION` en la base |

### Archivos backend creados

```
backend/src/main/resources/db/changelog/020-01-add-verification-decision-columns.sql
backend/src/main/java/cr/ac/ucr/chambapp/handlers/queries/verification/GetPendingProviderProfilesQuery.java
backend/src/main/java/cr/ac/ucr/chambapp/handlers/queries/verification/GetProviderProfileQuery.java
backend/src/main/java/cr/ac/ucr/chambapp/handlers/queries/verification/impl/GetPendingProviderProfilesQueryImpl.java
backend/src/main/java/cr/ac/ucr/chambapp/handlers/queries/verification/impl/GetProviderProfileQueryImpl.java
backend/src/main/java/cr/ac/ucr/chambapp/handlers/commands/verification/ApproveProviderProfileHandler.java
backend/src/main/java/cr/ac/ucr/chambapp/handlers/commands/verification/RejectProviderProfileHandler.java
backend/src/main/java/cr/ac/ucr/chambapp/handlers/commands/verification/impl/ApproveProviderProfileHandlerImpl.java
backend/src/main/java/cr/ac/ucr/chambapp/handlers/commands/verification/impl/RejectProviderProfileHandlerImpl.java
backend/src/main/java/cr/ac/ucr/chambapp/api/request/RejectProviderProfileRequest.java
backend/src/main/java/cr/ac/ucr/chambapp/api/responses/PendingProviderProfileResponse.java
backend/src/main/java/cr/ac/ucr/chambapp/api/responses/ProviderProfileDetailResponse.java
backend/src/main/java/cr/ac/ucr/chambapp/api/controllers/PendingProviderProfileQueriesController.java
backend/src/main/java/cr/ac/ucr/chambapp/api/controllers/ProviderProfileReviewQueriesController.java
backend/src/main/java/cr/ac/ucr/chambapp/api/controllers/ApproveProviderProfileController.java
backend/src/main/java/cr/ac/ucr/chambapp/api/controllers/RejectProviderProfileController.java
backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/queries/verification/GetPendingProviderProfilesQueryTests.java
backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/queries/verification/GetProviderProfileReviewQueryTests.java
backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/commands/verification/ApproveProviderProfileHandlerTests.java
backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/commands/verification/RejectProviderProfileHandlerTests.java
```

### Archivos backend modificados

```
backend/src/main/resources/db/changelog/db.changelog-master.xml   (changeSet 020-01 al final)
backend/src/main/java/cr/ac/ucr/chambapp/exception/ErrorCode.java (PROVIDER_PROFILE_NOT_PENDING, REASON_TOO_LONG)
backend/src/main/java/cr/ac/ucr/chambapp/persistence/model/ProviderProfileEntity.java
backend/src/main/java/cr/ac/ucr/chambapp/persistence/repositories/ProviderProfileRepository.java
```

---

## 2. Contrato HTTP que consume el frontend

Prefijo: `GET/PUT /api/private/admin/provider-profiles` — protegido por `WebSecurityConfig` para rol `ADMIN`.
El token se envía solo porque el prefijo es `/api/private/` (`http.service.ts` lo hace automáticamente).

> **Atención, desviación respecto al plan**: el `plan.md` dice `POST /{id}/approval` y `POST /{id}/rejection`.
> La implementación real usa **`PUT`**. El frontend debe usar `PUT` (ver §6, decisión D-2).

| Método | Ruta | Petición | Éxito | Errores |
| --- | --- | --- | --- | --- |
| `GET` | `/api/private/admin/provider-profiles` | — | `200` `PendingProviderProfileResponse[]` (puede ser `[]`) | — |
| `GET` | `/api/private/admin/provider-profiles/{id}` | — | `200` `ProviderProfileDetailResponse` | `400` 7004 |
| `PUT` | `/api/private/admin/provider-profiles/{id}/approval` | sin cuerpo | `200` `ProviderProfileDetailResponse` | `400` 7004, `400` 8001 |
| `PUT` | `/api/private/admin/provider-profiles/{id}/rejection` | `{ "reason": string \| null }` | `200` `ProviderProfileDetailResponse` | `400` 1002 (con `params: ["reason"]`), `400` 8002, `400` 7004, `400` 8001 |

### Forma exacta de las respuestas

`PendingProviderProfileResponse` (elemento de la lista):

```json
{
  "id": "uuid",
  "fullName": "Mario Solís Vega",
  "identificationNumber": "1-0000-0002",
  "email": "mario.solis@correo.cr",
  "phone": "80000004",
  "categories": ["Flete"],
  "coverageCantons": ["Cartago, Cartago", "Cartago, Paraíso"],
  "registeredAt": "2026-10-14T09:00:00-06:00"
}
```

`ProviderProfileDetailResponse` (detalle, y respuesta de aprobar/rechazar): los mismos campos más

```json
{
  "status": "PENDING_VERIFICATION | ACTIVE | REJECTED",
  "rejectionReason": null,
  "decidedAt": null
}
```

Notas de contrato:
- `identificationNumber` ya viene **formateado** con guiones (`000000000` → `0-0000-0000`); no se formatea en el frontend.
- `coverageCantons` viene como `"Provincia, Cantón"` y en orden alfabético; no se compone ni se ordena en el frontend.
- `categories` son nombres, ordenados alfabéticamente.
- Un perfil pendiente cuya cuenta no existiera se omite de la lista (no es un caso posible en la práctica: `account_id` es obligatorio).
- Nunca se envían `bankAccountIban`, `accountId` ni el hash de la contraseña (FR-018).
- Los errores son `ErrorResponse` (`frontend/src/services/api.types.ts`): `{ message, code, correlationId, params }`;
  `getErrorMessage` ya sustituye `{0}` con `params`.

### Orden de la lista

`ORDER BY createdAt ASC, id ASC`: el más antiguo primero.

### Reglas de validación que ya aplica el backend (el frontend solo las refleja)

| Situación | Resultado |
| --- | --- |
| `reason` ausente, `""`, solo espacios o `"   "` | `400` 1002 con `params: ["reason"]` (FA-02) — se valida **antes** de tocar la base |
| `reason` recortado de espacios con más de 500 caracteres | `400` 8002 |
| `reason` de exactamente 500 tras recortar | aceptado |
| Perfil que no existe | `400` 7004 |
| Perfil con estado distinto de `PENDING_VERIFICATION` | `400` 8001 (incluye el estado en `params`) |

---

## 3. Lo que falta en el frontend (T026–T037)

Estructura esperada, calcada de `features/service-categories` y `features/health`:

```
frontend/src/features/provider-verification/
  types/provider-verification.types.ts
  api/provider-verification.service.ts
  hooks/usePendingProviderProfiles.ts
  hooks/useProviderProfileDetail.ts
  hooks/useApproveProviderProfile.ts
  hooks/useRejectProviderProfile.ts
  components/PendingProviderProfileList/PendingProviderProfileList.tsx + .module.css
  components/ProviderProfileDetail/ProviderProfileDetail.tsx + .module.css
  components/RejectionForm/RejectionForm.tsx + .module.css
  index.ts
frontend/src/pages/PendingProviderProfilesPage/PendingProviderProfilesPage.tsx
frontend/src/pages/ProviderProfileReviewPage/ProviderProfileReviewPage.tsx
frontend/src/routes/AppRoutes.tsx   (modificar)
```

| Tarea | Qué falta |
| --- | --- |
| T026 | Tipos `PendingProviderProfile`, `ProviderProfileDetail`, `RejectProviderProfileRequest` espejo de los DTO de §2; sin `any` |
| T027 | `provider-verification.service.ts` con `doGet`/`doPut` (no `doPost`): lista, detalle, aprobar, rechazar |
| T028 | `usePendingProviderProfiles` (clave `['pending-provider-profiles']`) y `useProviderProfileDetail` (clave `['provider-profile', id]`), ambos con `retry: false` |
| T029 | `useApproveProviderProfile` y `useRejectProviderProfile` (`useMutation`; al ir bien invalidar `['pending-provider-profiles']` y `['provider-profile', id]`) |
| T030 | `PendingProviderProfileList`: una fila por perfil con nombre, identificación (ya formateada), correo, teléfono, categorías, cantones, fecha de registro y enlace a la revisión; mensaje en español de FA-03 si la lista está vacía |
| T031 | `ProviderProfileDetail`: todos los campos, el estado y, si fue rechazado, el motivo; ocultar los controles de decisión si el estado no es `PENDING_VERIFICATION` |
| T032 | `RejectionForm`: `textarea` con `maxLength={500}` y contador `n/500`; los mensajes del servidor (FA-02, 8002) llegan por `error` |
| T033 | `PendingProviderProfilesPage`: título `Perfiles pendientes de verificación`, estados de carga/error con `getErrorMessage`, la lista |
| T034 | `ProviderProfileReviewPage`: detalle, aprobar con confirmación, rechazar con `RejectionForm`, estados `isPending`/`isError`, volver a la lista tras decidir |
| T035 | `features/provider-verification/index.ts` (export nombrados, `export type` para los tipos) y rutas `/admin/provider-profiles` y `/admin/provider-profiles/:id` dentro del guard `ADMIN` de `AppRoutes.tsx`; enlace «Perfiles pendientes de verificación» en el landing `/admin/*` |
| T036 | `npm run build` y `npm run lint` sin errores ni advertencias; `features/provider-verification/` no importa de otra feature |
| T037 | Prueba manual con el Administrador demo: enlace desde el inicio, orden de la lista, FA-03 con la lista vacía, detalle con todos los campos, aprobación (vuelve a la lista y el perfil desaparece), rechazo con motivo, rechazo con motivo vacío, contador que se detiene en 500, y una sesión `CLIENT` que no llega a `/admin/provider-profiles` |

### Piezas existentes que hay que reutilizar (no crear de nuevo)

| Necesidad | Dónde |
| --- | --- |
| `doGet`, `doPut`, `doPost`, `http`, token y redirección en 401 | `frontend/src/services/http.service.ts` |
| `getErrorMessage`, `getErrorResponse` | `frontend/src/services/apiError.ts` |
| Tipo `ErrorResponse` | `frontend/src/services/api.types.ts` |
| Patrón de feature (servicio + hooks + `index.ts`) | `frontend/src/features/service-categories/` |
| Guard de rol y layout | `frontend/src/routes/RequireRole.tsx`, `MainLayout` |
| Guard `ADMIN` de rutas | `AppRoutes.tsx`, bloque `<Route element={<RequireRole allowedRole="ADMIN" />}>` |

`doPut` **no existe** todavía en `http.service.ts`. Por la desviación D-2 (el backend usa `PUT`), el servicio del
frontend necesita un verbo `PUT`. La opción recomendada es añadir `doPut` a `http.service.ts` como un cambio
mínimo de una línea, siguiendo exactamente el patrón de `doPatch`:

```ts
export const doPut = async <T>(url: string, body?: unknown): Promise<T> => {
  const response = await http.put<T>(url, body);
  return response.data;
};
```

Esto queda fuera de la spec del frontend: consúltese con el ingeniero antes de tocar `http.service.ts`.

---

## 4. Documentación pendiente (T038–T040)

| Tarea | Archivo |
| --- | --- |
| T038 | `docs/03-casos-de-uso/CU-10-verificar-prestador.md` — registrar las decisiones de esta spec: la revisión usa nombre, identificación, correo, teléfono, categorías y cantones |
| T039 | `docs/04-pruebas/CU-10-verificar-prestador.feature` — sustituir los pasos sobre fotografías por los datos declarados |
| T040 | `docs/07-construccion/brechas-de-requerimientos.md` — agregar las dos filas nuevas (fotografías y notificaciones, brechas 12 y 14) |

---

## 5. Cómo validar el backend antes de probar el frontend

```bash
# 1. Base de datos (Docker)
docker compose up -d

# 2. Backend
cd backend
.\gradlew.bat bootRun          # Windows PowerShell
# ./gradlew bootRun            # bash

# 3. Con un token de ADMIN (login en /api/public/auth/login), probar el .feature a mano
GET  http://localhost:8080/api/private/admin/provider-profiles
GET  http://localhost:8080/api/private/admin/provider-profiles/<id>
PUT  http://localhost:8080/api/private/admin/provider-profiles/<id>/approval
PUT  http://localhost:8080/api/private/admin/provider-profiles/<id>/rejection   {"reason":"..."}
```

Para tener un perfil pendiente de muestra está el changeset `012-02` (contexto `demo`).

---

## 6. Decisiones tomadas que no estaban literales en la spec

| # | Decisión | Motivo |
| --- | --- | --- |
| D-1 | Pruebas de `GetProviderProfileReviewQueryTests` usan el nombre de clase `GetProviderProfileQueryTests` que pide T014 pero viven en el archivo `GetProviderProfileReviewQueryTests.java` | El nombre de clase se mantiene; el archivo se nombró igual que la tarea para localizarlo |
| D-2 | **El backend implementa aprobar/rechazar con `PUT`**, no con `POST` como dice `plan.md` | Así está en `ApproveProviderProfileController` y `RejectProviderProfileController` (código previo de la rama). **El frontend debe usar `PUT`**; si se quiere alinear con el plan, hay que cambiar los dos controladores y su documentación |
| D-3 | Los cuatro archivos de prueba de verificación corrigen números mágicos (`15000`, `35000`, `10`, `500`, `501`) con constantes | Checkstyle los marcaba como error; no se tocaron las reglas |
| D-4 | Las pruebas de rechazo con motivo inválido ya no montan un perfil (`givenAProfile`) | El handler valida el motivo antes de consultar la base; montar el mock dejaba *stubs* sin usar y Mockito fallaba (`UnnecessaryStubbingException`) |
| D-5 | `pendingProfileIsApprovedAndTheReasonIsCleared` y demás nombres de T021 se conservan como están en el archivo existente, que difiere ligeramente en nombres | El archivo ya existía en la rama con esos nombres |

---

## 7. Fuera de alcance (mencionado, no tocado)

- Un `doPut` en `http.service.ts` (§3) es un cambio mínimo necesario para consumir el contrato actual, pero
  no aparece en la spec del frontend; confirmar con el ingeniero.
- Notificaciones al prestador (brecha 14): diferidas por la spec; el prestador consulta su estado con la
  consulta de CU-02.
- Fotografías del documento (brecha 12): diferidas; la revisión se hace con los datos declarados.
