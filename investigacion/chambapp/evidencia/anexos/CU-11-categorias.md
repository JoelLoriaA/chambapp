# Especificación: CU-11, crear y listar categorías de servicio

## 1. Objetivo

Permitir que el Administrador de la Plataforma vea todas las categorías de servicio con su estado y cree una categoría nueva, con las validaciones de RF-12. La funcionalidad se construye como una rebanada de punta a punta: pantalla, *endpoint*, *handler* y base de datos existente.

## 2. Origen

- Caso de uso: [CU-11, Mantener categorías de servicio](../../../../docs/03-casos-de-uso/CU-11-mantener-categorias-de-servicio.md)
- Requerimiento: [RF-12, Mantener categorías de servicio](../../../../docs/02-requerimientos/funcionales/RF-12-mantener-categorias-de-servicio.md)
- Escenarios: [CU-11-mantener-categorias-de-servicio.feature](../../../../docs/04-pruebas/CU-11-mantener-categorias-de-servicio.feature)
- Lineamientos: [backend](../../../../docs/05-diseno/lineamientos-backend.md), [frontend](../../../../docs/05-diseno/lineamientos-frontend.md), [base de datos](../../../../docs/05-diseno/lineamientos-base-de-datos.md)

## 3. Alcance

**Incluye:**

- Paso 2 del flujo principal: listar **todas** las categorías (activas e inactivas) con nombre, tarifa mínima, tarifa máxima, porcentaje de comisión y estado.
- Pasos 3 a 7 del flujo principal: crear una categoría, que queda en estado activo.
- FA-03: faltan datos o los valores no son válidos.
- FA-04: el nombre ya pertenece a otra categoría.

**Excluye:**

- FA-01 (modificar), FA-02 (desactivar) y FA-05 (cancelar).
- Las pantallas de otros casos de uso que consumen las categorías activas (CU-01 y CU-02).
- El inicio de sesión (CU-09), el enrutador, las guardas `RequireSession` y `RequireRol`, el interceptor del token y cualquier contexto de sesión en el frontend.

## 4. Lo que ya existe y debe reutilizarse

No se crea ninguna migración, no se modifica ningún *changeset* y no se modifica `CategoriaServicioEntity`.

| Archivo | Qué aporta | Acción |
|---------|------------|--------|
| `backend/src/main/resources/db/changelog/001-crear-tabla-categoria-servicio.sql` | Tabla `categoria_servicio` con `id`, `nombre VARCHAR(80)`, `tarifa_minima NUMERIC(12,2)`, `tarifa_maxima NUMERIC(12,2)`, `porcentaje_comision NUMERIC(5,2)`, `activa BOOLEAN`, y las restricciones `uq_categoria_servicio_nombre`, `ck_categoria_servicio_tarifa_minima`, `ck_categoria_servicio_rango_tarifa` y `ck_categoria_servicio_porcentaje_comision` | No se toca |
| `backend/src/main/resources/db/changelog/002-insertar-categorias-iniciales.sql` | Las tres categorías iniciales | No se toca |
| `backend/src/main/java/cr/ac/ucr/chambapp/persistence/model/CategoriaServicioEntity.java` | Entidad con *getters* y el constructor público `CategoriaServicioEntity(nombre, tarifaMinima, tarifaMaxima, porcentajeComision)`, que deja `activa = true` | Se usa tal cual |
| `backend/src/main/java/cr/ac/ucr/chambapp/persistence/repositories/CategoriaServicioRepository.java` | Repositorio con `countByActivaTrue()` | Se le agregan dos métodos (sección 5.3) |
| `backend/src/main/java/cr/ac/ucr/chambapp/exception/ErrorCode.java` | `CAMPOS_REQUERIDOS (1002)` | Se le agregan cuatro códigos (sección 5.4) |
| `backend/src/main/java/cr/ac/ucr/chambapp/api/responses/ErrorResponse.java` | `ErrorResponse.of(ErrorCode, correlationId, params...)` | Se usa tal cual |
| `backend/src/main/java/cr/ac/ucr/chambapp/api/controllers/SaludController.java` y `handlers/queries/salud/` | Modelo de controlador, consulta e implementación | Modelo a imitar |
| `backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/queries/salud/ConsultarSaludQueryTests.java` | Modelo de prueba con Mockito | Modelo a imitar |
| `frontend/src/features/salud/` | Modelo de *feature*: `api/`, `hooks/`, `types/`, `components/`, `index.ts` | Modelo a imitar |
| `frontend/src/services/http.service.ts` | Instancia única de Axios y `doGet` | Se le agrega `doPost` (sección 6.1) |
| `frontend/src/services/apiError.ts` | `obtenerMensajeDeError(error)` | Se usa tal cual para mostrar errores del backend |
| `frontend/src/pages/InicioPage/InicioPage.tsx` | Modelo de página contenedora | Modelo a imitar |

## 5. Backend

Componente lógico: `categorias`. Paquete base: `cr.ac.ucr.chambapp`.

### 5.1 Crear categoría (comando)

| Elemento | Valor |
|----------|-------|
| Ruta | `POST /api/private/admin/categorias` |
| Controlador | `api.controllers.CrearCategoriaController`, con `@RequestMapping("/api/private/admin/categorias")` y un método `@PostMapping` |
| Interfaz | `handlers.commands.categorias.CrearCategoriaHandler` |
| Implementación | `handlers.commands.categorias.impl.CrearCategoriaHandlerImpl`, `@Component`, `@Transactional` en `handle` |
| Request | `api.request.CrearCategoriaRequest` |
| Response | `api.responses.CategoriaResponse` |

**Request** (`record`, JSON en *camelCase*):

| Campo | Tipo | Anotaciones |
|-------|------|-------------|
| `nombre` | `String` | Ninguna |
| `tarifaMinima` | `BigDecimal` | Ninguna |
| `tarifaMaxima` | `BigDecimal` | Ninguna |
| `porcentajeComision` | `BigDecimal` | Ninguna |

El controlador recibe `@Valid @RequestBody CrearCategoriaRequest`. Los campos no llevan restricciones de Bean Validation porque todas las validaciones del paso 6 se hacen en el *handler* y se devuelven como variantes del `Result` (ver la decisión 1 de la sección final).

**Contrato del *handler*:**

```java
public interface CrearCategoriaHandler {

    Result handle(Command command);

    record Command(String nombre, BigDecimal tarifaMinima, BigDecimal tarifaMaxima,
                   BigDecimal porcentajeComision) {
    }

    sealed interface Result {
        record Creada(UUID id, String nombre, BigDecimal tarifaMinima, BigDecimal tarifaMaxima,
                      BigDecimal porcentajeComision, boolean activa) implements Result {
        }
        record DatoFaltante(String campo) implements Result {
        }
        record TarifaMinimaInvalida() implements Result {
        }
        record RangoTarifaInvalido() implements Result {
        }
        record ComisionFueraDeRango() implements Result {
        }
        record NombreDuplicado(String nombre) implements Result {
        }
    }
}
```

**Reglas del *handler*,** evaluadas en este orden. La primera que falla define el `Result` y no se llama a `save`:

1. El nombre se normaliza con `strip()`. Si el nombre es `null` o queda vacío, devuelve `DatoFaltante("nombre")`.
2. Si `tarifaMinima` es `null`, devuelve `DatoFaltante("tarifaMinima")`. Igual con `tarifaMaxima` y `porcentajeComision`, en ese orden.
3. Si `tarifaMinima` es menor o igual a `0`, devuelve `TarifaMinimaInvalida`.
4. Si `tarifaMaxima` es menor que `tarifaMinima`, devuelve `RangoTarifaInvalido`. Una tarifa máxima igual a la mínima es válida.
5. Si `porcentajeComision` es menor que `0` o mayor que `100`, devuelve `ComisionFueraDeRango`. Los extremos `0` y `100` son válidos. El `100` se declara como constante (`COMISION_MAXIMA`), porque Checkstyle tiene activo `MagicNumber`.
6. Si `existsByNombreIgnoreCase(nombreNormalizado)` es `true`, devuelve `NombreDuplicado(nombreNormalizado)`.
7. Crea `new CategoriaServicioEntity(nombreNormalizado, tarifaMinima, tarifaMaxima, porcentajeComision)`, la guarda con `save` y devuelve `Creada` con los datos de la entidad guardada.

Las comparaciones de `BigDecimal` se hacen con `compareTo`, nunca con `equals`.

**Traducción del `Result` a HTTP** en el controlador, con un `switch` exhaustivo y sin `default`:

| Variante | HTTP | Cuerpo |
|----------|------|--------|
| `Creada` | `200 OK` | `CategoriaResponse` |
| `DatoFaltante` | `400` | `ErrorResponse.of(CAMPOS_REQUERIDOS, correlationId, campo)` |
| `TarifaMinimaInvalida` | `400` | `ErrorResponse.of(TARIFA_MINIMA_INVALIDA, correlationId)` |
| `RangoTarifaInvalido` | `400` | `ErrorResponse.of(RANGO_TARIFA_INVALIDO, correlationId)` |
| `ComisionFueraDeRango` | `400` | `ErrorResponse.of(COMISION_FUERA_DE_RANGO, correlationId)` |
| `NombreDuplicado` | `400` | `ErrorResponse.of(CATEGORIA_DUPLICADA, correlationId, nombre)` |

`correlationId` se obtiene de `SessionContextHolder.getSession().correlationId()`.

### 5.2 Listar categorías (consulta)

| Elemento | Valor |
|----------|-------|
| Ruta | `GET /api/private/admin/categorias` |
| Controlador | `api.controllers.CategoriaQueriesController`, con `@RequestMapping("/api/private/admin/categorias")` y un método `@GetMapping` |
| Interfaz | `handlers.queries.categorias.ConsultarCategoriasQuery` |
| Implementación | `handlers.queries.categorias.impl.ConsultarCategoriasQueryImpl`, `@Component`, `@Transactional(readOnly = true)` en `query` |
| Response | `List<CategoriaResponse>` dentro de `ResponseEntity` |

**Contrato:**

```java
public interface ConsultarCategoriasQuery {

    Result query();

    sealed interface Result {
        record Encontradas(List<Categoria> categorias) implements Result {
        }
    }

    record Categoria(UUID id, String nombre, BigDecimal tarifaMinima, BigDecimal tarifaMaxima,
                     BigDecimal porcentajeComision, boolean activa) {
    }
}
```

**Reglas:**

- Devuelve todas las categorías, activas e inactivas, ordenadas por nombre ascendente con `findAllByOrderByNombreAsc()`.
- Cada entidad se convierte en `Categoria` dentro de `query`. La entidad no sale del método.
- Si no hay categorías, devuelve `Encontradas` con una lista vacía.

| Variante | HTTP | Cuerpo |
|----------|------|--------|
| `Encontradas` | `200 OK` | Lista de `CategoriaResponse` |

### 5.3 Repositorio

Se agregan dos métodos a `CategoriaServicioRepository`, sin `@Query`:

```java
boolean existsByNombreIgnoreCase(String nombre);

List<CategoriaServicioEntity> findAllByOrderByNombreAsc();
```

`countByActivaTrue()` se conserva sin cambios.

### 5.4 Códigos de error

Se agregan a `ErrorCode`, en un bloque con el comentario `// Prestadores y categorías 3000 - 3999`:

| Constante | Código | Mensaje |
|-----------|--------|---------|
| `CATEGORIA_DUPLICADA` | `3001` | `El nombre de la categoría ya está en uso` |
| `TARIFA_MINIMA_INVALIDA` | `3002` | `La tarifa mínima debe ser mayor que ₡0` |
| `RANGO_TARIFA_INVALIDO` | `3003` | `La tarifa máxima no puede ser menor que la tarifa mínima` |
| `COMISION_FUERA_DE_RANGO` | `3004` | `El porcentaje de comisión debe estar entre 0 % y 100 %` |

Para los datos faltantes se reutiliza `CAMPOS_REQUERIDOS (1002)`, con el nombre del campo en `params[0]`.

### 5.5 Response

`api.responses.CategoriaResponse` (`record`), usado por las dos operaciones:

| Campo | Tipo |
|-------|------|
| `id` | `UUID` |
| `nombre` | `String` |
| `tarifaMinima` | `BigDecimal` |
| `tarifaMaxima` | `BigDecimal` |
| `porcentajeComision` | `BigDecimal` |
| `activa` | `boolean` |

## 6. Frontend

### 6.1 Servicio global

Se agrega a `frontend/src/services/http.service.ts`, con la misma forma que `doGet`:

```ts
export const doPost = async <T, B>(url: string, body: B): Promise<T> => { /* http.post */ };
```

No se modifica nada más de `services/`.

### 6.2 Feature `categorias`

Ruta: `frontend/src/features/categorias/`.

| Archivo | Contenido |
|---------|-----------|
| `types/categorias.types.ts` | `CategoriaResponse` (`id: string`, `nombre: string`, `tarifaMinima: number`, `tarifaMaxima: number`, `porcentajeComision: number`, `activa: boolean`) y `CrearCategoriaRequest` (`nombre: string`, `tarifaMinima: number \| null`, `tarifaMaxima: number \| null`, `porcentajeComision: number \| null`) |
| `api/categorias.service.ts` | `consultarCategorias(): Promise<CategoriaResponse[]>` con `doGet('/api/private/admin/categorias')`, y `crearCategoria(datos: CrearCategoriaRequest): Promise<CategoriaResponse>` con `doPost('/api/private/admin/categorias', datos)` |
| `hooks/useCategorias.ts` | `useQuery` con `queryKey: ['categorias', 'admin']`, `queryFn: consultarCategorias` y `retry: false` |
| `hooks/useCrearCategoria.ts` | `useMutation` con `mutationFn: crearCategoria`. En `onSuccess` invalida `['categorias', 'admin']` con `queryClient.invalidateQueries` |
| `hooks/useCategoriaForm.ts` | Estado local de los cuatro campos, `errores` por campo, `cambiarCampo`, `validar(): boolean` y `limpiar()`. En el mismo archivo exporta la función pura `validarCategoria(datos)`, que aplica las reglas 1 a 5 de la sección 5.1 en el mismo orden y devuelve un mensaje por campo inválido |
| `components/ListaCategorias/ListaCategorias.tsx` y `.module.css` | Presentación. Recibe `categorias: CategoriaResponse[]`. Dibuja una tabla con las columnas Nombre, Tarifa mínima, Tarifa máxima, Comisión y Estado. Montos con `₡` y separador de miles, comisión con `%`, estado como `Activa` o `Inactiva`. `key` = `id` |
| `components/CategoriaForm/CategoriaForm.tsx` y `.module.css` | Presentación. Recibe los valores, los errores por campo, `enviando: boolean`, `onCambio(campo, valor)` y `onConfirmar()`. Cuatro campos con etiqueta: Nombre (texto), Tarifa mínima (₡), Tarifa máxima (₡) y Comisión (%), estos tres con `type="number"`. Un campo numérico vacío se envía como `null`. Botón `Crear categoría`, deshabilitado mientras `enviando` es `true`. El error de cada campo se muestra debajo del campo |
| `index.ts` | Exporta `ListaCategorias`, `CategoriaForm`, `useCategorias`, `useCrearCategoria`, `useCategoriaForm` y los tipos con `export type` |

**Mensajes de `validarCategoria`:**

| Regla | Mensaje |
|-------|---------|
| Falta el nombre | `Falta el nombre` |
| Falta la tarifa mínima | `Falta la tarifa mínima` |
| Falta la tarifa máxima | `Falta la tarifa máxima` |
| Falta la comisión | `Falta el porcentaje de comisión` |
| Tarifa mínima ≤ 0 | `La tarifa mínima debe ser mayor que ₡0` |
| Máxima < mínima | `La tarifa máxima no puede ser menor que la tarifa mínima` |
| Comisión fuera de 0 a 100 | `El porcentaje de comisión debe estar entre 0 % y 100 %` |

### 6.3 Página

`frontend/src/pages/CategoriasPage/CategoriasPage.tsx`, contenedor:

- Usa `useCategorias`, `useCrearCategoria` y `useCategoriaForm`, importados desde `@/features/categorias`.
- Título `Categorías de servicio`.
- Lista: mientras carga muestra `Consultando las categorías...`. Si falla, muestra `obtenerMensajeDeError(error)` en un `<p role="alert">`. Si responde, dibuja `ListaCategorias`.
- Formulario: al confirmar, llama a `validar()`. Si hay errores, no llama al backend. Si no hay errores, llama a `mutate`.
- Si la mutación falla, muestra `obtenerMensajeDeError(error)` en un `<p role="alert">` encima del botón y conserva lo escrito.
- Si la mutación termina bien, limpia el formulario y la lista se actualiza por la invalidación.

### 6.4 Cómo se llega a la página

No hay enrutador y no se agregan dependencias. `frontend/src/App.tsx` muestra `InicioPage` y, debajo, `CategoriasPage` (ver la decisión 4 de la sección final).

## 7. Criterios de aceptación

Valores iniciales (Background del `.feature`): Limpieza de tanque séptico (₡60 000, ₡120 000, 10 %), Flete (₡25 000, ₡50 000, 12 %) y Reparación de urgencia (₡20 000, ₡45 000, 15 %), todas activas.

1. **CA-01, crear categoría válida.** Dado que no existe la categoría "Desatoro de cañerías", cuando se crea con tarifa mínima 15000, tarifa máxima 35000 y comisión 12, entonces se guarda una categoría activa con esos valores y la respuesta es `200` con `activa: true`.
2. **CA-02, listar categorías con su estado.** Dadas las tres categorías iniciales, cuando se consultan las categorías, entonces la respuesta es `200` con las tres, cada una con nombre, tarifa mínima, tarifa máxima, porcentaje de comisión y `activa`, ordenadas por nombre. Una categoría inactiva también aparece, con `activa: false`.
3. **CA-03, tarifa máxima menor que la mínima (FA-03a).** Cuando se intenta crear "Mudanza local" con tarifa mínima 40000, tarifa máxima 30000 y comisión 12, entonces no se guarda y la respuesta es `400` con el código `3003`.
4. **CA-04, tarifa mínima ₡0 (FA-03b).** Cuando se intenta crear "Mudanza local" con tarifa mínima 0, tarifa máxima 30000 y comisión 12, entonces no se guarda y la respuesta es `400` con el código `3002`.
5. **CA-05, comisión mayor que 100 % (FA-03c).** Cuando se intenta crear "Mudanza local" con tarifa mínima 30000, tarifa máxima 60000 y comisión 120, entonces no se guarda y la respuesta es `400` con el código `3004`.
6. **CA-06, falta la tarifa máxima (FA-03d).** Cuando se intenta crear "Mudanza local" con tarifa mínima 30000, sin tarifa máxima y con comisión 12, entonces no se guarda y la respuesta es `400` con el código `1002` y `params[0] = "tarifaMaxima"`. En el frontend, el formulario muestra `Falta la tarifa máxima` sin llamar al backend.
7. **CA-07, nombre duplicado (FA-04).** Dado que existe "Flete", cuando se intenta crear "Flete" con tarifa mínima 30000, tarifa máxima 60000 y comisión 10, entonces no se guarda, la respuesta es `400` con el código `3001` y `params[0] = "Flete"`, y "Flete" conserva ₡25 000, ₡50 000 y 12 %.

## 8. Pruebas requeridas

Pruebas unitarias con JUnit 5 y Mockito (`@ExtendWith(MockitoExtension.class)`, `@Mock` del repositorio, `@InjectMocks` de la implementación), con la estructura Given, When, Then de `ConsultarSaludQueryTests`. No usan base de datos ni contexto de Spring.

**`backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/commands/categorias/CrearCategoriaHandlerTests.java`**

| Método | Criterio | Qué verifica |
|--------|----------|--------------|
| `crearCategoriaValidaDebeRegistrarlaActiva` | CA-01 | `save` se llama una vez con una entidad activa y esos valores, y el resultado es `Creada` con los mismos valores. El `save` simulado devuelve su argumento; no se verifica el `id` |
| `tarifaMaximaMenorQueMinimaDebeRechazarse` | CA-03 | Resultado `RangoTarifaInvalido` y `save` nunca se llama |
| `tarifaMinimaCeroDebeRechazarse` | CA-04 | Resultado `TarifaMinimaInvalida` y `save` nunca se llama |
| `comisionMayorQueCienDebeRechazarse` | CA-05 | Resultado `ComisionFueraDeRango` y `save` nunca se llama |
| `faltaTarifaMaximaDebeRechazarse` | CA-06 | Resultado `DatoFaltante("tarifaMaxima")` y `save` nunca se llama |
| `nombreDuplicadoDebeRechazarse` | CA-07 | Con `existsByNombreIgnoreCase("Flete")` en `true`, el resultado es `NombreDuplicado("Flete")` y `save` nunca se llama |

**`backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/queries/categorias/ConsultarCategoriasQueryTests.java`**

| Método | Criterio | Qué verifica |
|--------|----------|--------------|
| `consultarCategoriasDebeDevolverTodasConSuEstado` | CA-02 | Con `findAllByOrderByNombreAsc()` simulado con las tres iniciales y una inactiva, el resultado es `Encontradas` con cuatro `Categoria` en el mismo orden y con su `activa` |

Los montos de las pruebas se declaran como constantes `BigDecimal` (Checkstyle `MagicNumber`).

## 9. Verificación

La tarea está terminada cuando estos comandos terminan sin errores ni advertencias:

```bash
# desde backend/
./gradlew build          # Windows PowerShell: .\gradlew.bat build

# desde frontend/
npm run build
npm run lint
```

`./gradlew build` corre Checkstyle, las pruebas unitarias y `StructureValidationTests` (ArchUnit). Si una regla falla, se corrige el código; no se modifican las reglas.

Revisión del ingeniero, además de los comandos:

- `git diff --stat` no muestra cambios en `db/changelog/`, `CategoriaServicioEntity.java`, `WebSecurityConfig.java`, `build.gradle.kts`, `package.json` ni `backend/config/`.
- Los controladores no importan nada de `persistence`.
- `frontend/src/features/categorias/` no importa de otra *feature*.

## 10. Fuera de alcance y limitaciones

- **Sin prueba de punta a punta.** Las rutas `/api/private/admin/**` exigen un token con el rol `ADMINISTRADOR` y todavía no existe el CU-09. Desde la aplicación, la lista responde `401` y la página muestra `No autorizado`. La validación del formulario sí se puede ver en el navegador, porque no llama al backend.
- **Sin prueba de seguridad.** No se incluye la prueba de que un Cliente recibe `403` en `/api/private/admin/categorias` (lineamientos del backend, sección 11), porque requiere armar un token de prueba.
- **Disponibilidad para CU-01 y CU-02.** Los pasos del `.feature` que dicen que la categoría aparece al publicar una solicitud y al registrar un perfil no se verifican, porque esas pantallas no existen. La categoría queda con `activa = true`, que es la condición que usarán.
- **Concurrencia.** Si dos peticiones crean el mismo nombre al mismo tiempo, la segunda falla por la restricción `uq_categoria_servicio_nombre` y responde `400` con `ERROR_DESCONOCIDO`. No se maneja de otra forma.
- **Fuera de alcance:** FA-01, FA-02, FA-05, el enrutador, la sesión en el frontend y los métodos `doPatch` y `doDelete`.

## Decisiones de diseño aprobadas

Decisiones que no estaban definidas en el CU-11, el RF-12 ni los lineamientos. El equipo las revisó y las aprobó el 1 de noviembre de 2026; forman parte de esta especificación.

1. **Validaciones en el *handler* y no con Bean Validation.** El `GlobalExceptionHandler` actual convierte un error de `@Valid` en `400` con `ERROR_DESCONOCIDO`, sin decir qué campo falló, y FA-03 pide informar cuál dato es incorrecto. Por eso el Request no lleva anotaciones y cada regla es una variante del `Result`. La alternativa es agregar un manejador de `MethodArgumentNotValidException` al `GlobalExceptionHandler`.
2. **Nombres nuevos.** `CrearCategoriaHandler`, `CrearCategoriaController`, `ConsultarCategoriasQuery`, `CategoriaQueriesController`, `CategoriaResponse`, `useCategorias`, `useCrearCategoria`, `useCategoriaForm`, `ListaCategorias`, `CategoriaForm` y `CategoriasPage`. Los lineamientos solo nombran `useCategoriasActivas` y `CategoriaSelector`, que sirven a CU-01, no a esta pantalla.
3. **Códigos de error.** `CATEGORIA_DUPLICADA` viene de los lineamientos. `TARIFA_MINIMA_INVALIDA`, `RANGO_TARIFA_INVALIDO`, `COMISION_FUERA_DE_RANGO`, los números 3001 a 3004 y los textos de los mensajes son propuestos. El dato faltante reutiliza `CAMPOS_REQUERIDOS` con el campo en `params`, en lugar de un código por campo.
4. **Acceso a la página.** `App.tsx` muestra `InicioPage` y `CategoriasPage` una debajo de la otra. Las alternativas son reemplazar `InicioPage` o no tocar `App.tsx` y verificar solo con `build` y `lint`.
5. **Nombre duplicado sin distinguir mayúsculas y sin espacios al inicio ni al final.** "flete" y " Flete " se consideran iguales a "Flete". La restricción `UNIQUE` de la base sí distingue mayúsculas, así que la base aceptaría "flete".
6. **Orden de la lista** por nombre ascendente. El CU-11 no define un orden.
7. **Respuesta `200` y no `201`** al crear, siguiendo la tabla de códigos de los lineamientos del backend.
8. **Límites que no salen del CU-11 ni del RF-12** y que esta especificación no valida: nombre de más de 80 caracteres (`VARCHAR(80)`) y montos o porcentajes con más de dos decimales (`NUMERIC(12,2)` y `NUMERIC(5,2)`). Hoy terminarían en un error de la base.
9. **Se agrega `doPost` a `services/http.service.ts`.** Los lineamientos del frontend lo dan por existente, pero el archivo solo tiene `doGet`.
