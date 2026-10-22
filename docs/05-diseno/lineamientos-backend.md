# Lineamientos del backend

Reglas que el grupo sigue al construir el backend en el PC3. Parten de la arquitectura de referencia del proyecto base del curso (`spring-boot-base-app`) y cada una trae un ejemplo de los casos de uso de ChambApp. La justificación del estilo y de los componentes lógicos está en la [arquitectura](arquitectura.md).

Las reglas marcadas con **(ArchUnit)** se verifican automáticamente en `StructureValidationTests`. Si una se incumple, la compilación falla.

## 1. Organización de paquetes

**Regla:** el primer nivel de paquetes es la **capa técnica**, como en el proyecto base. Dentro de `handlers`, el segundo nivel es el **componente lógico**, para que las carpetas digan qué hace el sistema.

```text
cr.ac.ucr.chambapp
├── api
│   ├── controllers          # <<boundary>> @RestController
│   ├── request              # DTO de entrada
│   ├── responses            # DTO de salida, incluido ErrorResponse
│   └── tareas               # <<boundary>> del actor Tiempo (@Scheduled)
├── handlers                 # <<control>> un caso de uso por interfaz
│   ├── commands
│   │   └── <componente>/    # interfaces de comandos
│   │       └── impl/        # sus implementaciones
│   └── queries
│       └── <componente>/    # interfaces de consultas
│           └── impl/
├── providers                # <<boundary>> integraciones externas
├── persistence
│   ├── model                # <<entity>> entidades JPA
│   └── repositories         # repositorios de Spring Data
├── exception                # BusinessException y ErrorCode
├── security                 # JWT, filtro, configuración de seguridad y CORS
└── session                  # Session y SessionContextHolder
```

| Componente lógico | Carpeta en `handlers` | Casos de uso |
|-------------------|-----------------------|--------------|
| Acceso | `commands/acceso` | CU-09 |
| Registro de clientes | `commands/clientes` | CU-08 |
| Perfiles de prestador | `commands/prestadores` | CU-02, CU-14 |
| Verificación de prestadores | `commands/verificacion`, `queries/verificacion` | CU-10 |
| Catálogo de categorías | `commands/categorias`, `queries/categorias` | CU-11 |
| Publicación de solicitudes | `commands/solicitudes` | CU-01 |
| Respuesta a solicitudes | `commands/respuestas`, `queries/respuestas` | CU-03 |
| Contratación | `commands/contratacion` | CU-04 |
| Seguimiento del servicio | `commands/seguimiento`, `queries/seguimiento` | CU-05, CU-15 |
| Calificación | `commands/calificaciones` | CU-06 |
| Historial y comprobantes | `queries/historial` | CU-12, CU-13 |
| Pagos | `commands/pagos` | CU-16 |
| Comisiones | `commands/comisiones`, `queries/comisiones` | CU-07 |
| Liquidación semanal | `commands/liquidaciones`, `queries/liquidaciones` | CU-17 |

**Justificación:** la capa arriba es la arquitectura de referencia del curso, y la verifica ArchUnit. El componente debajo responde a la idea de que la carpeta es arquitectura: al abrir `handlers/commands/` se ve qué hace ChambApp, y el issue de un caso de uso cae en una sola carpeta de componente.

**Dependencias entre capas (ArchUnit):** `api` (presentación) solo la usan `security` y las pruebas; `handlers` (flujo de trabajo) solo la usa `api`; `persistence` solo la usan `handlers` y `security`. `providers` no es una capa sino un conjunto de componentes que solo usan los *handlers*; su regla de ArchUnit se agrega junto con la primera integración, en el PC3, porque ArchUnit rechaza reglas sobre paquetes que todavía no existen.

## 2. Controladores (`<<boundary>>`)

**Hacen:**
- Recibir un DTO de `api.request`, validado con Bean Validation (`@Valid`), y como máximo un identificador UUID de la ruta **(ArchUnit)**.
- Tomar al usuario actual de `SessionContextHolder.getSession()`, nunca del cuerpo de la petición.
- Armar el `Command` o `Query` y llamar al *handler* **por su interfaz**.
- Traducir cada variante del `Result` a HTTP con un `switch` exhaustivo, y devolver un DTO de `api.responses` o un `ResponseEntity` **(ArchUnit)**.

**Tienen prohibido:**
- Contener reglas de negocio.
- Usar entidades o repositorios **(ArchUnit)**.
- Tener más de 7 métodos públicos **(ArchUnit)**.
- Atrapar excepciones: de eso se encarga `GlobalExceptionHandler`.

**Organización:** un controlador por comando y un controlador de consultas por recurso, como en el proyecto base (`RegisterUserController`, `UserQueriesController`).

**Ejemplo (CU-03, Responder a solicitud disponible):** el controlador no sabe que la tarifa debe estar dentro del rango de la categoría. Solo traduce los resultados que el *handler* le devuelve.

```java
@RestController
@RequestMapping("/api/private/prestador/solicitudes")
public class ResponderSolicitudController {

    private final ResponderSolicitudHandler handler;

    public ResponderSolicitudController(ResponderSolicitudHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/{solicitudId}/respuestas")
    public ResponseEntity<?> responder(@PathVariable UUID solicitudId,
                                       @Valid @RequestBody ResponderSolicitudRequest request) {
        var session = SessionContextHolder.getSession();
        var result = handler.handle(new ResponderSolicitudHandler.Command(
                session.id(), solicitudId, request.tarifaPropuesta()));
        return switch (result) {
            case ResponderSolicitudHandler.Result.Registrada registrada ->
                    ResponseEntity.ok(new RespuestaResponse(registrada.respuestaId()));
            case ResponderSolicitudHandler.Result.TarifaFueraDeRango fuera ->
                    ResponseEntity.badRequest().body(ErrorResponse.of(ErrorCode.TARIFA_FUERA_DE_RANGO,
                            session.correlationId(), fuera.minima().toString(), fuera.maxima().toString()));
            case ResponderSolicitudHandler.Result.SolicitudNoDisponible ignored ->
                    ResponseEntity.badRequest().body(ErrorResponse.of(ErrorCode.SOLICITUD_NO_DISPONIBLE,
                            session.correlationId()));
        };
    }
}
```

**Códigos de respuesta**, iguales a los del proyecto base:

| Situación | Código | Cuerpo |
|-----------|--------|--------|
| Resultado exitoso | `200 OK` | DTO de `api.responses` |
| Resultado esperado de un flujo alternativo | `400 Bad Request` | `ErrorResponse` con su `ErrorCode` |
| Sin token o con token inválido en `/api/private/**` | `401 Unauthorized` | `ErrorResponse` con `NO_AUTORIZADO` |
| Rol que no corresponde a la ruta (RS-03, punto 2) | `403 Forbidden` | Vacío |
| `BusinessException` que revirtió una operación | `500 Internal Server Error` | `ErrorResponse` con su `ErrorCode` |

**Frontera del actor Tiempo:** el CU-17 lo inicia el cierre semanal. Su *boundary* es una clase con `@Scheduled` en `api.tareas`, que cumple las mismas reglas que un controlador: no tiene lógica y llama a un solo *handler*.

```java
@Scheduled(cron = "0 0 4 * * MON", zone = "America/Costa_Rica")
public void cerrarSemana() {
    liquidarGananciasHandler.handle(new LiquidarGananciasHandler.Command(LocalDate.now()));
}
```

## 3. Handlers (`<<control>>`)

**Regla:** cada caso de uso es **un comando o una consulta, nunca ambos** (CQRS). Se define con **una interfaz** que contiene, en el mismo archivo, su entrada y todos sus resultados posibles.

| Tipo | Interfaz | Método | Implementación |
|------|----------|--------|----------------|
| Comando (cambia datos) | `handlers.commands.<componente>.<Accion>Handler` con `record Command` y `sealed interface Result` | `Result handle(Command command)` | `<Accion>HandlerImpl` en `.impl`, `@Component`, con un solo método público **(ArchUnit)** |
| Consulta (solo lee) | `handlers.queries.<componente>.<Consulta>Query` con `sealed interface Result` | `Result query(...)` | `<Consulta>QueryImpl` en `.impl`, `@Component`, con un solo método público **(ArchUnit)** |

- La implementación **es** el componente de negocio. No existe una capa `service` aparte.
- La interfaz y su `Command`, `Query` y `Result` no pueden usar clases de `persistence` **(ArchUnit)**. Las entidades nunca salen del método `handle`: se convierten explícitamente en las variantes del `Result`.
- Las dependencias se inyectan por constructor.

**Justificación:** un servicio por entidad, como un `SolicitudService` con los CU-01, CU-03, CU-04, CU-05 y CU-15, tendría cinco razones para cambiar (cohesión baja) y obligaría a todos sus consumidores a depender de métodos que no usan (incumple la segregación de interfaces). Con una interfaz por caso de uso, cada contrato tiene un solo método y el issue `CU-04` lleva directamente a `ContratarPrestadorHandler`.

**Transacciones:** se delimitan con `@Transactional` en el método `handle` de la implementación, y con `@Transactional(readOnly = true)` en el método `query` de las consultas.

**Ejemplo (CU-04, Contratar prestador):** confirmar al prestador elegido, descartar a los demás y liberar los datos de contacto (RS-02) ocurren en un solo `handle`. Si algo falla, ninguna de las tres cosas queda a medias.

```java
@Component
public class ContratarPrestadorHandlerImpl implements ContratarPrestadorHandler {

    private final SolicitudRepository solicitudRepository;

    public ContratarPrestadorHandlerImpl(SolicitudRepository solicitudRepository) {
        this.solicitudRepository = solicitudRepository;
    }

    @Override
    @Transactional
    public Result handle(Command command) {
        var solicitud = solicitudRepository.findByIdAndClienteId(command.solicitudId(), command.clienteId());
        if (solicitud.isEmpty()) {
            return new Result.SolicitudNoEncontrada();
        }
        if (!solicitud.get().estaPendiente()) {
            return new Result.SolicitudYaContratada();
        }
        solicitud.get().contratar(command.respuestaId());
        return new Result.Contratada(solicitud.get().getId(), command.respuestaId());
    }
}
```

## 4. Persistencia (`<<entity>>`)

### Entidades

- Una entidad por tabla en `persistence.model`, con el sufijo `Entity`: `SolicitudEntity`, `CategoriaServicioEntity`.
- **Identificador UUID** con `@GeneratedValue(strategy = GenerationType.UUID)`.
- Los estados son `enum` guardados como texto (`@Enumerated(EnumType.STRING)`).
- Los montos se manejan como `BigDecimal`.
- Constructor `protected` sin argumentos para JPA, y un constructor público o un *builder* (ver [Builder](#builder-crear-objetos-con-muchos-datos-en-un-estado-válido)) que deja la entidad en un estado válido.
- Las reglas que solo dependen del estado de la entidad viven en la entidad, en métodos que nombran la acción del caso de uso, en lugar de *setters* públicos.

**Ejemplo (CU-10, Verificar prestador):** RF-11 indica que solo se aprueban o rechazan perfiles en estado "Pendiente de verificación". `PrestadorEntity` expone `estaPendienteDeVerificacion()`, `aprobar()` y `rechazar(motivo)`. Así, `VerificarPrestadorHandlerImpl` devuelve `Result.PerfilYaVerificado` sin conocer el detalle de los estados.

### Repositorios

- Interfaces en `persistence.repositories` que extienden `JpaRepository<Entidad, UUID>`, sin `@Repository` **(ArchUnit)**.
- Consultas derivadas del nombre del método. Se usa `@Query` en JPQL solo cuando el nombre sería ilegible, y no se escribe SQL nativo.
- Los métodos se nombran por lo que el caso de uso necesita.

**Ejemplo (configuración inicial y CU-01):**

```java
public interface CategoriaServicioRepository extends JpaRepository<CategoriaServicioEntity, UUID> {

    long countByActivaTrue();

    Optional<CategoriaServicioEntity> findByIdAndActivaTrue(UUID id);
}
```

### Migraciones

- Cada cambio de esquema es un **nuevo** *changeset* de Liquibase registrado en `db.changelog-master.xml`, con su archivo SQL numerado (`003-crear-tabla-solicitud.sql`).
- Un *changeset* que ya se aplicó nunca se edita.
- Las convenciones de nombres de tablas y restricciones están en los [lineamientos de base de datos](lineamientos-base-de-datos.md).

## 5. Objetos de transferencia

| Objeto | Dónde vive | Cruza |
|--------|------------|-------|
| `...Request` (`record`, con Bean Validation) | `api.request` | Frontend → controlador |
| `Command` / `Query` (`record`) | Dentro de la interfaz del *handler* | Controlador → *handler* |
| `Result` (`sealed interface` con `record`) | Dentro de la interfaz del *handler* | *Handler* → controlador |
| `...Response` (`record`) y `ErrorResponse` | `api.responses` | Controlador → frontend |
| `...Entity` | `persistence.model` | Nunca sale de `handlers` |

**Por qué las entidades no se exponen:**
1. **Privacidad (RS-02):** en el CU-03, el prestador ve una solicitud pendiente sin el teléfono ni la ubicación exacta del cliente. `SolicitudDisponibleResponse` simplemente no tiene esos campos. Si se devolviera `SolicitudEntity`, bastaría un descuido para exponerlos.
2. **Seguridad (RS-03, punto 5):** la entidad de la cuenta guarda el *hash* de la contraseña, y ningún `Result` ni `Response` lo incluye.
3. **Estabilidad del contrato:** un cambio en una tabla no rompe al frontend mientras el DTO se mantenga.

## 6. Manejo de errores

**Regla: los resultados primero, las excepciones solo para *rollback*.**

- Todo resultado **esperado** de un caso de uso es una variante del `Result`, nunca una excepción ni `null`. Los flujos alternativos de los casos de uso son exactamente esas variantes.
- `BusinessException` (no verificada, con un `ErrorCode`, un constructor y un *builder*) se lanza **solo** para revertir una operación que ya estaba en curso.
- Un único `GlobalExceptionHandler` atrapa `BusinessException` (500) y cualquier otro error (400 con `ERROR_DESCONOCIDO`), siempre con el identificador de correlación de la sesión.

| Flujo del caso de uso | Cómo se modela |
|-----------------------|----------------|
| CU-08, FA-03: el correo ya pertenece a otra cuenta | `Result.CorreoEnUso` → 400 con `CORREO_EN_USO` |
| CU-09, FA-01: correo o contraseña incorrectos | `Result.CredencialesInvalidas` → 400 con `CREDENCIALES_INVALIDAS` |
| CU-11, FA-04: el nombre de la categoría ya existe | `Result.NombreDuplicado` → 400 con `CATEGORIA_DUPLICADA` |
| CU-16, FA-01: el procesador rechaza la reserva | `Result.ReservaRechazada` → 400 con `RESERVA_RECHAZADA` |
| Al completar un servicio (CU-05), el cobro con tarjeta falla después de cambiar el estado | `BusinessException(COBRO_FALLIDO)`: la transacción se revierte y el servicio no queda completado sin cobrar |

**Códigos (`ErrorCode`):** se agrupan por rangos, con el mensaje en español.

| Rango | Uso |
|-------|-----|
| 1000 – 1999 | Validaciones generales (`CAMPOS_REQUERIDOS`, `ERROR_DESCONOCIDO`) |
| 2000 – 2999 | Acceso y cuentas (`CORREO_EN_USO`, `CREDENCIALES_INVALIDAS`, `CUENTA_BLOQUEADA`) |
| 3000 – 3999 | Prestadores y categorías (`PERFIL_YA_VERIFICADO`, `CATEGORIA_DUPLICADA`) |
| 4000 – 4999 | Solicitudes y servicios (`TARIFA_FUERA_DE_RANGO`, `SOLICITUD_NO_DISPONIBLE`) |
| 5000 – 5999 | Pagos y liquidaciones (`RESERVA_RECHAZADA`, `COBRO_FALLIDO`) |

## 7. Integraciones externas (`providers`)

**Regla:** toda dependencia externa se define como una interfaz propia en `providers`, y los *handlers* dependen solo de esa interfaz. La implementación concreta se inyecta.

```java
public interface ProcesadorDePagosProvider {

    Reserva reservar(UUID tarjetaId, BigDecimal monto);

    void cobrar(UUID reservaId, BigDecimal monto);

    void liberar(UUID reservaId);

    void transferir(String cuentaBancaria, BigDecimal monto);

    record Reserva(UUID reservaId, boolean aprobada) {
    }
}
```

En el PC3, `ProcesadorDePagosSimulado` implementa esta interfaz. Un procesador real se agrega como otra implementación, sin cambiar `PublicarSolicitudHandlerImpl` (CU-01, CU-16) ni `LiquidarGananciasHandlerImpl` (CU-17). Esto aplica la **inversión de dependencias**: el *handler* (alto nivel) y el procesador (bajo nivel) dependen de la misma abstracción.

## 8. Patrones de diseño

Se aplican solo donde resuelven un problema concreto del proyecto.

### Strategy: registrar la comisión según el método de pago (RF-14)

**Problema:** cuando un servicio se completa, la comisión se registra de dos formas distintas. Con tarjeta queda retenida del cobro; en efectivo se suma al saldo pendiente del prestador. Un `if` o `switch` sobre el método de pago dentro del *handler* sería cohesión lógica y acoplamiento de control, y obligaría a modificar el *handler* cuando aparezca otro método de pago (Abierto/Cerrado).

```java
public interface RegistroDeComision {
    void registrar(UUID servicioId, UUID prestadorId, BigDecimal comision);
}

public class ComisionRetenida implements RegistroDeComision { /* pago con tarjeta */ }

public class ComisionASaldoPendiente implements RegistroDeComision { /* pago en efectivo */ }
```

### Factory: elegir la estrategia de comisión

**Problema:** decidir qué estrategia crear según el método de pago no debe mezclarse con la lógica del cálculo. `RegistroDeComisionFactory.para(metodoPago)` encapsula esa decisión, y `RegistrarComisionHandlerImpl` no conoce las clases concretas.

```java
public RegistroDeComision para(MetodoPago metodoPago) {
    return switch (metodoPago) {
        case TARJETA -> comisionRetenida;
        case EFECTIVO -> comisionASaldoPendiente;
    };
}
```

El único `switch` sobre el método de pago queda en la fábrica, y es exhaustivo sobre el `enum`.

### Observer: reaccionar cuando un servicio se completa (CU-05)

**Problema:** al completarse un servicio hay que cobrar la tarjeta (CU-16), registrar la comisión (RF-14) y generar el comprobante (CU-13). Si `CompletarServicioHandlerImpl` llamara a los tres, el componente Seguimiento dependería de Pagos, Comisiones e Historial (ver el análisis de acoplamiento en la [arquitectura](arquitectura.md#decisión-el-seguimiento-no-debe-saber-demasiado)).

**Solución:** el *handler* publica un evento y cada componente interesado lo escucha por su cuenta.

```java
public record ServicioCompletadoEvent(UUID servicioId, UUID prestadorId, BigDecimal tarifaFinal,
                                      MetodoPago metodoPago) {
}
```

| Suscriptor | Componente | Reacción |
|------------|------------|----------|
| `CobrarServicioCompletado` | Pagos | Cobra la tarifa final y libera el resto de la reserva (CU-16) |
| `RegistrarComisionDeServicioCompletado` | Comisiones | Usa la fábrica y la estrategia de comisión (RF-14) |
| `GenerarComprobanteDeServicioCompletado` | Historial y comprobantes | Genera el comprobante (CU-13) |

- El evento se publica con `ApplicationEventPublisher` de Spring y se escucha con `@EventListener`. Los suscriptores corren dentro de la misma transacción, así que si el cobro falla, la `BusinessException` revierte también el cambio de estado.
- Cada suscriptor se nombra con la reacción que produce, para que buscar "ServicioCompletado" muestre todo lo que pasa al completar un servicio.

### Builder: crear objetos con muchos datos en un estado válido

**Problema:** algunas entidades se crean con muchos datos a la vez. Una solicitud del CU-01 lleva cliente, categoría, descripción, ubicación, tarifa propuesta, método de pago y reserva. Un constructor con siete parámetros es fácil de llamar con dos valores en el orden equivocado (por ejemplo, la tarifa y la reserva), y los *setters* públicos permitirían dejar la entidad a medio llenar.

**Solución:** la clase expone un *builder* que nombra cada dato y valida todo en `build()`, igual que `BusinessException` y `Session` en el proyecto base.

```java
SolicitudEntity solicitud = SolicitudEntity.builder()
        .clienteId(command.clienteId())
        .categoria(categoria)
        .descripcion(command.descripcion())
        .ubicacion(command.ubicacion())
        .tarifaPropuesta(command.tarifaPropuesta())
        .metodoPago(command.metodoPago())
        .reservaId(reserva.reservaId())
        .build();
```

- El constructor de la entidad es privado y recibe el *builder*; el constructor `protected` sin argumentos queda solo para JPA.
- `build()` deja la entidad en su estado inicial (la solicitud nace "Pendiente") y lanza `IllegalStateException` si falta un dato obligatorio. Las reglas de negocio con resultado esperado, como la tarifa fuera de rango (RF-03), se revisan antes en el *handler* y se devuelven como variante del `Result`.
- Se usa en entidades con más de cuatro datos al crearse y en `BusinessException.builder(...)` cuando el mensaje lleva parámetros. Los `record` (`Command`, `Result`, `Response`) no lo necesitan, porque sus campos ya tienen nombre y no cambian.
- En las pruebas, el mismo *builder* permite armar datos de ejemplo cambiando solo el campo que interesa.

## 9. Seguridad y sesión

- Las rutas nuevas van bajo `/api/public/` solo si no requieren identificación: registro (CU-08), inicio de sesión (CU-09) y salud.
- Todas las demás van bajo `/api/private/<rol>/`, y el rol lo valida `WebSecurityConfig` (RS-03, punto 2): `cliente`, `prestador` o `admin`.
- El usuario actual siempre se obtiene de `SessionContextHolder.getSession()`. Un *handler* nunca confía en un identificador de usuario que venga en el cuerpo de la petición.
- Las contraseñas se guardan con el `PasswordEncoder` (BCrypt) definido en `WebSecurityConfig` (RS-03, punto 5).
- El secreto del JWT se lee de la variable de ambiente `JWT_SECRET` y nunca se sube al repositorio.

## 10. Convenciones de nombres

| Elemento | Convención | Ejemplo |
|----------|------------|---------|
| Idioma | Español para el dominio. Se conservan en inglés los sufijos y nombres técnicos del proyecto base (`Controller`, `Handler`, `Query`, `Command`, `Result`, `Entity`, `Repository`, `Provider`, `Request`, `Response`) | `PublicarSolicitudHandler` |
| Comando | Verbo en infinitivo + objeto + `Handler`, igual al nombre del caso de uso | `ContratarPrestadorHandler` (CU-04) |
| Consulta | `Consultar` + objeto + `Query` | `ConsultarHistorialQuery` (CU-12) |
| Controlador | Nombre del comando + `Controller`, o recurso + `QueriesController` | `PublicarSolicitudController`, `SolicitudQueriesController` |
| Entidad | Concepto en singular + `Entity` | `SolicitudEntity` |
| Repositorio | Concepto + `Repository` | `SolicitudRepository` |
| *Provider* | Integración + `Provider` | `ProcesadorDePagosProvider` |
| Rutas | `/api/public/<recurso>` o `/api/private/<rol>/<recurso>`, con el recurso en plural y en minúsculas | `POST /api/private/cliente/solicitudes` (CU-01), `POST /api/private/prestador/solicitudes/{id}/respuestas` (CU-03) |
| JSON | Atributos en *camelCase* | `tarifaMinima`, `porcentajeComision` |
| Constantes | `UPPER_SNAKE_CASE`, sin números mágicos | `MAX_INTENTOS_FALLIDOS = 5` (RS-03, punto 4) |
| Pruebas | Clase + `Tests`; métodos en *camelCase* que describen el escenario del `.feature` | `ResponderSolicitudHandlerTests.tarifaMayorQueLaMaximaDebeSerRechazada` |

**Estilo de código:** convenciones de Sun verificadas con Checkstyle en cada compilación. Las líneas tienen como máximo 120 caracteres; no se usan importaciones con `*`; todo `if` lleva llaves; y no se dejan comentarios `TODO`.

## 11. Pruebas

- Cada *handler* nuevo o modificado tiene pruebas unitarias con JUnit 5 y Mockito, aisladas de la base de datos. Un método de prueba por escenario del `.feature` del caso de uso.
- `StructureValidationTests` (ArchUnit) verifica las reglas de capas y de nombres en cada compilación.
- `gradlew build` corre Checkstyle, las pruebas unitarias y las de arquitectura. Ningún PR se fusiona si falla.
- Cada historia de usuario del PC3 se construye como una **rebanada delgada de punta a punta**: pantalla, *endpoint*, *handler* y base de datos. No se construye una capa completa para todos los casos de uso antes de pasar a la siguiente.
- Los requisitos de seguridad de RS-03 se prueban aparte del flujo feliz, **llamando a la API directamente** sin sesión o con un rol que no corresponde. Por ejemplo, para el CU-11 se verifica que una petición de un Cliente a `/api/private/admin/categorias` recibe `403` y que el catálogo no cambia.
