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
│   └── tasks                # <<boundary>> del actor Tiempo (@Scheduled)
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
| Acceso | `commands/auth` | CU-09 |
| Registro de clientes | `commands/accounts` | CU-08 |
| Perfiles de prestador | `commands/providers`, `queries/providers` | CU-02 (CU-14 planificado) |
| Verificación de prestadores | `commands/verification`, `queries/verification` | CU-10 |
| Catálogo de categorías | `commands/categories`, `queries/categories` | CU-11 |
| Ubicaciones | `queries/locations` | CU-01, CU-02 |
| Publicación de solicitudes | `commands/requests`, `queries/requests` | CU-01 |
| Respuesta a solicitudes | `commands/replies`, `commands/dismissals`, `queries/availablerequests` | CU-03 |
| Contratación y seguimiento del servicio | `queries/replies`, `commands/services`, `queries/services` | CU-04, CU-05 (CU-15 planificado) |
| Salud del sistema | `queries/health` | — |
| Calificación | Planificado: `commands/ratings` | CU-06 |
| Historial y comprobantes | Planificado: `queries/history` | CU-12, CU-13 |
| Pagos | Planificado: `commands/payments` | CU-16 |
| Comisiones | Planificado: `commands/commissions`, `queries/commissions` | CU-07 |
| Liquidación semanal | Planificado: `commands/settlements`, `queries/settlements` | CU-17 |

**Justificación:** la capa arriba es la arquitectura de referencia del curso, y la verifica ArchUnit. El componente debajo responde a la idea de que la carpeta es arquitectura: al abrir `handlers/commands/` se ve qué hace ChambApp, y el issue de un caso de uso cae en una sola carpeta de componente.

**Dependencias entre capas (ArchUnit):** `api` (presentación) solo la usan `security` y las pruebas; `handlers` (flujo de trabajo) solo la usa `api`; `persistence` solo la usan `handlers` y `security`. `providers` no es una capa sino un conjunto de componentes que solo usan los *handlers*; su regla de ArchUnit se agrega junto con la primera integración, en el PC3, porque ArchUnit rechaza reglas sobre paquetes que todavía no existen.

## 2. Controladores (`<<boundary>>`)

**Hacen:**
- Recibir un DTO de `api.request` **sin Bean Validation** (sin `@Valid`) y, como máximo, un identificador UUID de la ruta **(ArchUnit)**. La validación se hace en el *handler* (sección 3).
- Tomar al usuario actual de `SessionContextHolder.getSession()`, nunca del cuerpo de la petición.
- Armar el `Command` o `Query` y llamar al *handler* **por su interfaz**.
- Traducir cada variante del `Result` a HTTP con un `switch` exhaustivo, y devolver un DTO de `api.responses` o un `ResponseEntity` **(ArchUnit)**.

**Tienen prohibido:**
- Contener reglas de negocio.
- Usar entidades o repositorios **(ArchUnit)**.
- Tener más de 7 métodos públicos **(ArchUnit)**.
- Atrapar excepciones: de eso se encarga `GlobalExceptionHandler`.

**Organización:** un controlador por comando y un controlador de consultas por recurso, como en el proyecto base (`RegisterUserController`, `UserQueriesController`).

**Referencia real:** `HealthController` (`GET /api/public/health`) es el controlador más pequeño que cumple todas las reglas: recibe `GetHealthQuery` por constructor, llama a `query()` y traduce el `Result` con un `switch` exhaustivo sin `default`.

**Ejemplo (CU-03, Responder a solicitud disponible):** el controlador no sabe que la tarifa debe estar dentro del rango de la categoría. Solo traduce los resultados que el *handler* le devuelve.

```java
@RestController
@RequestMapping("/api/private/service-provider/service-requests")
public class RespondToServiceRequestController {

    private final RespondToServiceRequestHandler handler;

    public RespondToServiceRequestController(RespondToServiceRequestHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/{requestId}/replies")
    public ResponseEntity<?> respond(@PathVariable UUID requestId,
                                       @RequestBody RespondToServiceRequestRequest request) {
        var session = SessionContextHolder.getSession();
        var result = handler.handle(new RespondToServiceRequestHandler.Command(
                session.id(), requestId, request.proposedFee()));
        return switch (result) {
            case RespondToServiceRequestHandler.Result.Registered registered ->
                    ResponseEntity.ok(new ReplyResponse(registered.replyId()));
            case RespondToServiceRequestHandler.Result.FeeOutOfRange outOfRange ->
                    ResponseEntity.badRequest().body(ErrorResponse.of(ErrorCode.FEE_OUT_OF_RANGE,
                            session.correlationId(), outOfRange.min().toString(), outOfRange.max().toString()));
            case RespondToServiceRequestHandler.Result.ServiceRequestUnavailable ignored ->
                    ResponseEntity.badRequest().body(ErrorResponse.of(ErrorCode.SERVICE_REQUEST_UNAVAILABLE,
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
| Sin token o con token inválido en `/api/private/**` | `401 Unauthorized` | `ErrorResponse` con `UNAUTHORIZED` |
| Rol que no corresponde a la ruta (RS-03, punto 2) | `403 Forbidden` | Vacío |
| `BusinessException` que revirtió una operación | `500 Internal Server Error` | `ErrorResponse` con su `ErrorCode` |

**Frontera del actor Tiempo:** el CU-17 lo inicia el cierre semanal. Su *boundary* es una clase con `@Scheduled` en `api.tasks`, que cumple las mismas reglas que un controlador: no tiene lógica y llama a un solo *handler*.

```java
@Scheduled(cron = "0 0 4 * * MON", zone = "America/Costa_Rica")
public void closeWeek() {
    settleEarningsHandler.handle(new SettleEarningsHandler.Command(LocalDate.now()));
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

**Justificación:** un servicio por entidad, como un `ServiceRequestService` con los CU-01, CU-03, CU-04, CU-05 y CU-15, tendría cinco razones para cambiar (cohesión baja) y obligaría a todos sus consumidores a depender de métodos que no usan (incumple la segregación de interfaces). Con una interfaz por caso de uso, cada contrato tiene un solo método y el issue `CU-04` lleva directamente a `HireServiceProviderHandler`.

**Validaciones:** se hacen en el *handler* y se devuelven como variantes del `Result` (por ejemplo `InvalidFields` → `REQUIRED_FIELDS`). No se usa Bean Validation (`@Valid`, `@NotBlank`, etc.) en los `Request` ni en los controladores (decisión 6 del issue #34 y principio II de la constitución del proyecto).

**Referencia real:** `GetHealthQuery` declara su único `Result` (`Available`) dentro de la interfaz, y `GetHealthQueryImpl` vive en `handlers.queries.health.impl`.

**Transacciones:** se delimitan con `@Transactional` en el método `handle` de la implementación, y con `@Transactional(readOnly = true)` en el método `query` de las consultas.

**Ejemplo (CU-04, Contratar prestador):** confirmar al prestador elegido, descartar a los demás y liberar los datos de contacto (RS-02) ocurren en un solo `handle`. Si algo falla, ninguna de las tres cosas queda a medias.

```java
@Component
public class HireServiceProviderHandlerImpl implements HireServiceProviderHandler {

    private final ServiceRequestRepository serviceRequestRepository;

    public HireServiceProviderHandlerImpl(ServiceRequestRepository serviceRequestRepository) {
        this.serviceRequestRepository = serviceRequestRepository;
    }

    @Override
    @Transactional
    public Result handle(Command command) {
        var serviceRequest = serviceRequestRepository.findByIdAndClientId(command.serviceRequestId(), command.clientId());
        if (serviceRequest.isEmpty()) {
            return new Result.ServiceRequestNotFound();
        }
        if (!serviceRequest.get().isPending()) {
            return new Result.ServiceRequestAlreadyHired();
        }
        serviceRequest.get().hire(command.replyId());
        return new Result.Hired(serviceRequest.get().getId(), command.replyId());
    }
}
```

## 4. Persistencia (`<<entity>>`)

### Entidades

- Una entidad por tabla en `persistence.model`, con el sufijo `Entity`. La tabla va en plural y los nombres de tablas y columnas están en inglés (`ServiceCategoryEntity` → `service_categories`, con columnas como `min_fee` y `commission_percentage`): `ServiceRequestEntity`, `ServiceCategoryEntity`.
- **Identificador UUID** con `@GeneratedValue(strategy = GenerationType.UUID)`.
- Los estados son `enum` guardados como texto (`@Enumerated(EnumType.STRING)`).
- Los montos se manejan como `BigDecimal`.
- Constructor `protected` sin argumentos para JPA, y un constructor público o un *builder* (ver [Builder](#builder-crear-objetos-con-muchos-datos-en-un-estado-válido)) que deja la entidad en un estado válido.
- Las reglas que solo dependen del estado de la entidad viven en la entidad, en métodos que nombran la acción del caso de uso, en lugar de *setters* públicos.

**Ejemplo real (CU-10, Verificar prestador):** RF-11 indica que solo se aprueban o rechazan perfiles en estado "Pendiente de verificación". `ProviderProfileEntity` expone `isPendingVerification()`, `approve(administratorId)` y `reject(reason, administratorId)`, que además registran quién decidió y cuándo (`decided_by`, `decided_at`). Así, `ApproveProviderProfileHandlerImpl` y `RejectProviderProfileHandlerImpl` devuelven `Result.ProfileNotPending` sin conocer el detalle de los estados.

**Referencia real:** `ServiceCategoryEntity` tiene identificador UUID, constructor `protected` sin argumentos para JPA, un constructor público que deja `active = true` y solo *getters*.

### Repositorios

- Interfaces en `persistence.repositories` que extienden `JpaRepository<Entidad, UUID>`, sin `@Repository` **(ArchUnit)**.
- Consultas derivadas del nombre del método. Se usa `@Query` en JPQL solo cuando el nombre sería ilegible, y no se escribe SQL nativo.
- Los métodos se nombran por lo que el caso de uso necesita.

**Ejemplo (configuración inicial y CU-01):**

```java
public interface ServiceCategoryRepository extends JpaRepository<ServiceCategoryEntity, UUID> {

    long countByActiveTrue();

    Optional<ServiceCategoryEntity> findByIdAndActiveTrue(UUID id);
}
```

### Migraciones

- Cada cambio de esquema es un **nuevo** *changeset* de Liquibase registrado en `db.changelog-master.xml`, con su archivo SQL numerado (`004-create-service-requests-table.sql`).
- Un *changeset* que ya se aplicó nunca se edita.
- Las convenciones de nombres de tablas y restricciones están en los [lineamientos de base de datos](lineamientos-base-de-datos.md).

## 5. Objetos de transferencia

| Objeto | Dónde vive | Cruza |
|--------|------------|-------|
| `...Request` (`record`, sin Bean Validation) | `api.request` | Frontend → controlador |
| `Command` / `Query` (`record`) | Dentro de la interfaz del *handler* | Controlador → *handler* |
| `Result` (`sealed interface` con `record`) | Dentro de la interfaz del *handler* | *Handler* → controlador |
| `...Response` (`record`) y `ErrorResponse` | `api.responses` | Controlador → frontend |
| `...Entity` | `persistence.model` | Nunca sale de `handlers` |

**Por qué las entidades no se exponen:**
1. **Privacidad (RS-02):** en el CU-03, el prestador ve una solicitud pendiente sin el teléfono ni la ubicación exacta del cliente. `AvailableServiceRequestResponse` simplemente no tiene esos campos. Si se devolviera `ServiceRequestEntity`, bastaría un descuido para exponerlos.
2. **Seguridad (RS-03, punto 5):** la entidad de la cuenta guarda el *hash* de la contraseña, y ningún `Result` ni `Response` lo incluye.
3. **Estabilidad del contrato:** un cambio en una tabla no rompe al frontend mientras el DTO se mantenga.

## 6. Manejo de errores

**Regla: los resultados primero, las excepciones solo para *rollback*.**

- Todo resultado **esperado** de un caso de uso, incluida la entrada inválida, es una variante del `Result`, nunca una excepción ni `null`. Los flujos alternativos de los casos de uso son exactamente esas variantes.
- `BusinessException` (no verificada, con un `ErrorCode`, un constructor y un *builder*) se lanza **solo** para revertir una operación que ya estaba en curso.
- Un único `GlobalExceptionHandler` atrapa `BusinessException` (500) y cualquier otro error (400 con `UNKNOWN_ERROR`), siempre con el identificador de correlación de la sesión.

| Flujo del caso de uso | Cómo se modela |
|-----------------------|----------------|
| CU-08, FA-03: el correo ya pertenece a otra cuenta | `Result.EmailInUse` → 400 con `EMAIL_IN_USE` |
| CU-09, FA-01: correo o contraseña incorrectos | `Result.InvalidCredentials` → 400 con `INVALID_CREDENTIALS` |
| CU-11, FA-04: el nombre de la categoría ya existe | `Result.DuplicateName` → 400 con `DUPLICATE_CATEGORY` |
| CU-16, FA-01: el procesador rechaza la reserva | `Result.HoldRejected` → 400 con `HOLD_REJECTED` |
| Al completar un servicio (CU-05), el cobro con tarjeta falla después de cambiar el estado | `BusinessException(CHARGE_FAILED)`: la transacción se revierte y el servicio no queda completado sin cobrar |

**Códigos (`ErrorCode`):** el nombre de la constante va en inglés y el mensaje que ve el usuario en español, como en `ErrorCode.java` (`UNAUTHORIZED(401, "No autorizado")`). Se agrupan por rangos.

| Rango | Uso |
|-------|-----|
| 1000 – 1999 | Validaciones generales (`REQUIRED_FIELDS`, `INVALID_EMAIL_FORMAT`) |
| 2000 – 2999 | Acceso y cuentas (`INVALID_CREDENTIALS`, `ACCOUNT_LOCKED`, `EMAIL_ALREADY_IN_USE`) |
| 3000 – 3999 | Categorías de servicio (`DUPLICATE_SERVICE_CATEGORY`, `SERVICE_CATEGORY_ALREADY_INACTIVE`) |
| 4000 – 4009 | Solicitudes de servicio (`SERVICE_CATEGORY_UNAVAILABLE`, `SERVICE_REQUEST_NOT_CANCELLABLE`) |
| 4010 – 4019 | Seguimiento del servicio (`INVALID_SERVICE_STATUS_TRANSITION`, `SERVICE_NOT_FOUND`) |
| 5000 – 5999 | Contratación (`SERVICE_REQUEST_ALREADY_HIRED`, `REPLY_NOT_AVAILABLE`) |
| 6000 – 6999 | Respuestas a solicitudes (`FEE_OUT_OF_RANGE`, `REPLY_ALREADY_SENT`) |
| 7000 – 7999 | Perfil del prestador (`IDENTIFICATION_ALREADY_IN_USE`, `INVALID_IBAN_FORMAT`) |
| 8000 – 8999 | Verificación de prestadores (`PROVIDER_PROFILE_NOT_PENDING`, `REASON_TOO_LONG`) |

Los pagos y las liquidaciones (CU-16, CU-17) tomarán el siguiente rango libre cuando se construyan.

## 7. Integraciones externas (`providers`)

**Regla:** toda dependencia externa se define como una interfaz propia en `providers`, y los *handlers* dependen solo de esa interfaz. La implementación concreta se inyecta.

```java
public interface PaymentProcessorProvider {

    Hold placeHold(UUID cardId, BigDecimal amount);

    void charge(UUID holdId, BigDecimal amount);

    void release(UUID holdId);

    void transfer(String bankAccount, BigDecimal amount);

    record Hold(UUID holdId, boolean approved) {
    }
}
```

En el PC3, `SimulatedPaymentProcessor` implementa esta interfaz. Un procesador real se agrega como otra implementación, sin cambiar `PublishServiceRequestHandlerImpl` (CU-01, CU-16) ni `SettleEarningsHandlerImpl` (CU-17). Esto aplica la **inversión de dependencias**: el *handler* (alto nivel) y el procesador (bajo nivel) dependen de la misma abstracción.

## 8. Patrones de diseño

Se aplican solo donde resuelven un problema concreto del proyecto.

### Strategy: registrar la comisión según el método de pago (RF-14)

**Problema:** cuando un servicio se completa, la comisión se registra de dos formas distintas. Con tarjeta queda retenida del cobro; en efectivo se suma al saldo pendiente del prestador. Un `if` o `switch` sobre el método de pago dentro del *handler* sería cohesión lógica y acoplamiento de control, y obligaría a modificar el *handler* cuando aparezca otro método de pago (Abierto/Cerrado).

```java
public interface CommissionRecorder {
    void record(UUID serviceId, UUID serviceProviderId, BigDecimal commission);
}

public class WithheldCommission implements CommissionRecorder { /* pago con tarjeta */ }

public class PendingBalanceCommission implements CommissionRecorder { /* pago en efectivo */ }
```

### Factory: elegir la estrategia de comisión

**Problema:** decidir qué estrategia crear según el método de pago no debe mezclarse con la lógica del cálculo. `CommissionRecorderFactory.forMethod(paymentMethod)` encapsula esa decisión, y `RecordCommissionHandlerImpl` no conoce las clases concretas.

```java
public CommissionRecorder forMethod(PaymentMethod paymentMethod) {
    return switch (paymentMethod) {
        case CARD -> withheldCommission;
        case CASH -> pendingBalanceCommission;
    };
}
```

El único `switch` sobre el método de pago queda en la fábrica, y es exhaustivo sobre el `enum`.

### Observer: reaccionar cuando un servicio se completa (CU-05)

**Problema:** al completarse un servicio hay que cobrar la tarjeta (CU-16), registrar la comisión (RF-14) y generar el comprobante (CU-13). Si `UpdateServiceStatusHandlerImpl` llamara a los tres, el componente Seguimiento dependería de Pagos, Comisiones e Historial (ver el análisis de acoplamiento en la [arquitectura](arquitectura.md#decisión-el-seguimiento-no-debe-saber-demasiado)).

**Solución:** el *handler* publica un evento y cada componente interesado lo escucha por su cuenta. El evento y sus suscriptores viven en `handlers/commands/services/events/`.

```java
public record ServiceCompletedEvent(UUID serviceId, UUID requestId, UUID clientId, UUID providerId,
                                    BigDecimal finalFee) {
}
```

| Suscriptor | Componente | Reacción |
|------------|------------|----------|
| `RegisterCommissionCompletedServiceListener` | Comisiones | Usa la fábrica y la estrategia de comisión (RF-14). Hoy es un *stub* que solo registra en bitácora |
| `GenerateReceiptCompletedServiceListener` | Historial y comprobantes | Genera el comprobante (CU-13). Hoy es un *stub* que solo registra en bitácora |
| Suscriptor de cobro (pendiente, CU-16) | Pagos | Cobrará la tarifa final y liberará el resto de la reserva cuando exista el pago con tarjeta; entonces el evento sumará el método de pago |

- El evento se publica con `ApplicationEventPublisher` de Spring y se escucha con `@EventListener`. Los suscriptores corren dentro de la misma transacción, así que si el cobro falla, la `BusinessException` revierte también el cambio de estado.
- Cada suscriptor se nombra con la reacción que produce y el sufijo `CompletedServiceListener`, para que buscar "CompletedService" muestre todo lo que pasa al completar un servicio.

### Builder: crear objetos con muchos datos en un estado válido

**Problema:** algunas entidades se crean con muchos datos a la vez. Una solicitud del CU-01 lleva cliente, categoría, descripción, ubicación, tarifa propuesta, método de pago y reserva. Un constructor con siete parámetros es fácil de llamar con dos valores en el orden equivocado (por ejemplo, la tarifa y la reserva), y los *setters* públicos permitirían dejar la entidad a medio llenar.

**Solución:** la clase expone un *builder* que nombra cada dato y valida todo en `build()`, igual que `BusinessException` y `Session` en el proyecto base.

```java
ServiceRequestEntity serviceRequest = ServiceRequestEntity.builder()
        .clientId(command.clientId())
        .category(category)
        .description(command.description())
        .location(command.location())
        .proposedFee(command.proposedFee())
        .paymentMethod(command.paymentMethod())
        .holdId(hold.holdId())
        .build();
```

- El constructor de la entidad es privado y recibe el *builder*; el constructor `protected` sin argumentos queda solo para JPA.
- `build()` deja la entidad en su estado inicial (la solicitud nace "Pendiente") y lanza `IllegalStateException` si falta un dato obligatorio. Las reglas de negocio con resultado esperado, como la tarifa fuera de rango (RF-03), se revisan antes en el *handler* y se devuelven como variante del `Result`.
- Se usa en entidades con más de cuatro datos al crearse y en `BusinessException.builder(...)` cuando el mensaje lleva parámetros. Los `record` (`Command`, `Result`, `Response`) no lo necesitan, porque sus campos ya tienen nombre y no cambian.
- En las pruebas, el mismo *builder* permite armar datos de ejemplo cambiando solo el campo que interesa.

## 9. Seguridad y sesión

- Las rutas nuevas van bajo `/api/public/` solo si no requieren identificación: registro (CU-08), inicio de sesión (CU-09) y `health`.
- Todas las demás van bajo `/api/private/<rol>/`, y el rol lo valida `WebSecurityConfig` (RS-03, punto 2): `client` (rol `CLIENT`), `service-provider` (rol `SERVICE_PROVIDER`) o `admin` (rol `ADMIN`).
- El usuario actual siempre se obtiene de `SessionContextHolder.getSession()`. Un *handler* nunca confía en un identificador de usuario que venga en el cuerpo de la petición.
- Las contraseñas se guardan con el `PasswordEncoder` (BCrypt) definido en `WebSecurityConfig` (RS-03, punto 5).
- El secreto del JWT se lee de la variable de ambiente `JWT_SECRET` y nunca se sube al repositorio.

### Matriz de permisos rol × ruta

Rutas implementadas en `main`. **Sí** = acceso permitido; **No** = rechazado (`403 Forbidden` para otro rol con sesión, `401 Unauthorized` para quien no tiene sesión en una ruta privada). Los prefijos privados los valida `WebSecurityConfig`: `/api/private/client/**`, `/api/private/service-provider/**` y `/api/private/admin/**`.

| Ruta | Método | CU | Sin sesión | Cliente | Prestador de Servicio | Administrador |
|------|--------|----|-----------|---------|-----------------------|---------------|
| `/api/public/health` | GET | — | Sí | Sí | Sí | Sí |
| `/api/public/auth/login` | POST | CU-09 | Sí | Sí | Sí | Sí |
| `/api/public/auth/register` | POST | CU-08 | Sí | Sí | Sí | Sí |
| `/api/public/auth/register/service-provider` | POST | CU-02 | Sí | Sí | Sí | Sí |
| `/api/public/service-categories` | GET | CU-02 | Sí | Sí | Sí | Sí |
| `/api/public/provinces` | GET | CU-01 | Sí | Sí | Sí | Sí |
| `/api/private/client/service-categories` | GET | CU-01 | No | Sí | No | No |
| `/api/private/client/service-requests` | POST | CU-01 | No | Sí | No | No |
| `/api/private/client/service-requests` | GET | CU-01 | No | Sí | No | No |
| `/api/private/client/service-requests/{id}/cancel` | POST | CU-01 | No | Sí | No | No |
| `/api/private/client/service-requests/{id}/replies` | GET | CU-04 | No | Sí | No | No |
| `/api/private/client/service-requests/{id}/hire` | POST | CU-04 | No | Sí | No | No |
| `/api/private/client/services` | GET | CU-04 | No | Sí | No | No |
| `/api/private/client/services/{id}/tracking` | GET | CU-05 | No | Sí | No | No |
| `/api/private/service-provider/profile` | GET | CU-02 | No | No | Sí | No |
| `/api/private/service-provider/service-requests` | GET | CU-03 | No | No | Sí | No |
| `/api/private/service-provider/service-requests/{id}` | GET | CU-03 | No | No | Sí | No |
| `/api/private/service-provider/service-requests/{id}/replies` | POST | CU-03 | No | No | Sí | No |
| `/api/private/service-provider/service-requests/{id}/dismissals` | POST | CU-03 | No | No | Sí | No |
| `/api/private/service-provider/services` | GET | CU-04 | No | No | Sí | No |
| `/api/private/service-provider/services/{id}/tracking` | GET | CU-05 | No | No | Sí | No |
| `/api/private/service-provider/services/{id}/status` | PATCH | CU-05 | No | No | Sí | No |
| `/api/private/admin/service-categories` | GET | CU-11 | No | No | No | Sí |
| `/api/private/admin/service-categories` | POST | CU-11 | No | No | No | Sí |
| `/api/private/admin/service-categories/{id}/deactivate` | PATCH | CU-11 | No | No | No | Sí |
| `/api/private/admin/provider-profiles` | GET | CU-10 | No | No | No | Sí |
| `/api/private/admin/provider-profiles/{id}` | GET | CU-10 | No | No | No | Sí |
| `/api/private/admin/provider-profiles/{id}/approval` | PUT | CU-10 | No | No | No | Sí |
| `/api/private/admin/provider-profiles/{id}/rejection` | PUT | CU-10 | No | No | No | Sí |

**Esta tabla se actualiza con cada caso de uso:** quien agrega una ruta agrega su fila en el mismo PR, y la tabla debe coincidir con `WebSecurityConfig`.

## 10. Convenciones de nombres

| Elemento | Convención | Ejemplo |
|----------|------------|---------|
| Idioma | Código en inglés: clases, paquetes, tablas, columnas, rutas y `ErrorCode`. Los textos que ve el usuario (incluidos los mensajes de `ErrorCode`) y los documentos van en español | `PublishServiceRequestHandler` |
| Comando | Verbo en infinitivo + objeto + `Handler`, igual al nombre del caso de uso | `HireServiceProviderHandler` (CU-04) |
| Consulta | `Get` + objeto + `Query` | `GetServiceHistoryQuery` (CU-12) |
| Controlador | Nombre del comando + `Controller`, o recurso + `QueriesController` | `PublishServiceRequestController`, `ServiceRequestQueriesController` |
| Entidad | Concepto en singular + `Entity` | `ServiceRequestEntity` |
| Repositorio | Concepto + `Repository` | `ServiceRequestRepository` |
| *Provider* | Integración + `Provider` | `PaymentProcessorProvider` |
| Rutas | `/api/public/<recurso>` o `/api/private/<rol>/<recurso>`, con el recurso en plural, en minúsculas y con guiones si tiene varias palabras | `POST /api/private/client/service-requests` (CU-01), `POST /api/private/service-provider/service-requests/{id}/replies` (CU-03) |
| JSON | Atributos en *camelCase* | `minFee`, `commissionPercentage` |
| Constantes | `UPPER_SNAKE_CASE`, sin números mágicos | `MAX_FAILED_ATTEMPTS = 5` (RS-03, punto 4) |
| Pruebas | Clase + `Tests`; métodos en inglés y en *camelCase* que describen el escenario del `.feature` | `RespondToServiceRequestHandlerTests.tarifaMayorQueLaMaximaDebeSerRechazada` |

**Estilo de código:** convenciones de Sun verificadas con Checkstyle en cada compilación. Las líneas tienen como máximo 120 caracteres; no se usan importaciones con `*`; todo `if` lleva llaves; y no se dejan comentarios `TODO`.

## 11. Pruebas

- Cada *handler* nuevo o modificado tiene pruebas unitarias con JUnit 5 y Mockito, aisladas de la base de datos. Un método de prueba por escenario del `.feature` del caso de uso.
- `StructureValidationTests` (ArchUnit) verifica las reglas de capas y de nombres en cada compilación.
- `gradlew build` corre Checkstyle, las pruebas unitarias y las de arquitectura. Ningún PR se fusiona si falla.
- Cada historia de usuario del PC3 se construye como una **rebanada delgada de punta a punta**: pantalla, *endpoint*, *handler* y base de datos. No se construye una capa completa para todos los casos de uso antes de pasar a la siguiente.
- Los requisitos de seguridad de RS-03 se prueban aparte del flujo feliz, **llamando a la API directamente** sin sesión o con un rol que no corresponde. Por ejemplo, para el CU-11 se verifica que una petición de un Cliente a `/api/private/admin/categories` recibe `403` y que el catálogo no cambia.
