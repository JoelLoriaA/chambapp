# Arquitectura de ChambApp

Este documento describe el diseño de sistema de ChambApp: los objetivos de diseño, el estilo arquitectónico, los componentes lógicos, la vista física, las capas con sus clases de diseño y la realización del CU-01. Las reglas detalladas para construir el backend están en los [lineamientos del backend](lineamientos-backend.md).

El backend parte del proyecto base del curso `spring-boot-base-app`, con sus mismas versiones (Java 26, Spring Boot 4.1 y Gradle 9.8), su arquitectura de capas con CQRS, su manejo de sesión y seguridad, y sus pruebas de estructura con ArchUnit. La única sustitución es la base de datos: PostgreSQL en lugar de H2.

## 1. Objetivos de diseño

Cada objetivo se deriva de un requerimiento suplementario o de una condición del proyecto:

| Origen | Objetivo de diseño | Decisión que provoca |
|--------|--------------------|----------------------|
| [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md): toda función exige sesión y cada rol accede solo a lo suyo | **Seguridad:** ninguna operación sobre datos de un usuario se ejecuta sin identificarlo | Rutas `/api/private/**` protegidas con JWT y separadas por rol (`client`, `service-provider`, `admin`; roles `CLIENT`, `SERVICE_PROVIDER` y `ADMIN`); la sesión de cada petición se lee con `SessionContextHolder`; contraseñas con BCrypt |
| [RS-02](../02-requerimientos/suplementarios/RS-02-privacidad-y-retencion-de-contacto-hasta-confirmacion.md): teléfono y ubicación exacta ocultos hasta la confirmación | **Privacidad:** el dato que no se debe ver no sale del servidor | Las entidades nunca llegan al frontend; los `Result` y los DTO de respuesta solo llevan los campos permitidos para el estado del servicio |
| El procesador de pagos se simula en el PC3 y podría reemplazarse por uno real (CU-16, CU-17) | **Extensibilidad:** cambiar una integración externa sin tocar los casos de uso | Toda integración externa se define como una interfaz en `providers` |
| Equipo de tres personas y un ciclo lectivo para construir 17 casos de uso | **Simplicidad y bajo costo:** una sola base de código que el equipo entienda y depure | Monolito en capas (sección 2) |

## 2. Estilo arquitectónico

### Ubicación en la matriz de estilos

| Despliegue · Partición | Técnico | Dominio |
|------------------------|---------|---------|
| **Monolítico** | **ChambApp: capas** | Monolito modular |
| **Distribuido** | Orientado a eventos | Microservicios |

ChambApp es un **monolito particionado técnicamente**, es decir, una **arquitectura en capas**:

- **Despliegue monolítico:** todo el backend es un único JAR que corre en un solo proceso, con una sola base de datos.
- **Partición técnica:** en los paquetes, la capa va arriba (`api`, `handlers`, `persistence`) y el dominio va debajo, en las subcarpetas de cada componente lógico (sección 3).
- **Capas cerradas:** `api` solo llama a `handlers`, y `handlers` solo llama a `persistence` y a `providers`. Ninguna capa se salta a la inferior de la inferior. La regla se verifica automáticamente con ArchUnit en cada compilación.

### Justificación con dos características arquitectónicas

1. **Simplicidad:** tres personas construyen 17 casos de uso en un ciclo lectivo. Una sola base de código, un solo despliegue y un *stack trace* completo cuando algo falla permiten que cualquiera del grupo entienda y depure todo el sistema.
2. **Confiabilidad de las operaciones que cruzan varios componentes:** contratar a un prestador (CU-04) confirma uno y descarta a los demás. Completar un servicio (CU-05) cobra la tarjeta (CU-16) y registra la comisión (RF-14). En un monolito cada una de estas operaciones es una sola transacción de base de datos, sin depender de la red. En un sistema distribuido habría que coordinar varios servicios y tolerar que la red falle a la mitad.

### Qué se pierde con esta decisión: el dominio queda repartido entre las capas

- **Escalabilidad por partes:** si la publicación de solicitudes recibiera mucho más tráfico que el resto, no se podría escalar solo esa parte. Hay que escalar el sistema completo.
- **Desplegabilidad:** cualquier cambio, aunque sea en un solo componente, obliga a desplegar todo el backend.
- **Aislamiento de fallos:** un error grave en cualquier componente puede dejar sin servicio a toda la aplicación.
- **Cambios de dominio costosos:** las capas facilitan los cambios técnicos y dificultan los de dominio. En ChambApp se comprueba comparando dos cambios concretos:

| Cambio | Tipo | Archivos que se tocan |
|--------|------|-----------------------|
| Agregar la calificación del prestador (CU-06) de punta a punta | De dominio | **Todas las capas:** la vista del frontend; `api.controllers.RateServiceProviderController`, `api.request.RateServiceProviderRequest` y `api.responses.RatingResponse`; `handlers.commands.calificaciones.RateServiceProviderHandler` y su implementación; `persistence.model.RatingEntity` y `persistence.repositories.RatingRepository`; un *changeset* nuevo de Liquibase registrado en `db.changelog-master.xml`; y sus pruebas |
| Cambiar PostgreSQL por otro motor relacional | Técnico | **Solo persistencia y configuración:** el *driver* en `build.gradle.kts`, la URL en `application.yml`, `docker-compose.yml` y los *changesets* que usan funciones propias de PostgreSQL, como `gen_random_uuid()` |

ChambApp todavía va a crecer por dominio (cada caso de uso del PC3 es un cambio de dominio), y ese es su costo principal con este estilo. Se mitiga agrupando los *handlers* por componente lógico (sección 3) y con las reglas de ArchUnit, que impiden que el código se vuelva una gran bola de lodo.

### Calificación del estilo para ChambApp

| Característica | Calificación del estilo en capas | ¿Es crítica para ChambApp? |
|----------------|----------------------------------|----------------------------|
| Simplicidad | ★★★★★ | Sí: tres personas y un ciclo lectivo |
| Rendimiento | ★★★ | No: no hay metas de tiempo de respuesta exigentes |
| Testabilidad | ★★ | Media: se compensa con pruebas unitarias por *handler* y pruebas de estructura con ArchUnit |
| Mantenibilidad y evolución | ★ | Media: se compensa con un *handler* por caso de uso y subcarpetas por componente |
| Escalabilidad y elasticidad | ★ | No en esta etapa: el uso esperado es de una región y sin picos masivos |
| Desplegabilidad y tolerancia a fallos | ★ | No en esta etapa: un solo equipo despliega todo junto |

Las características que el estilo califica bajo no son críticas para ChambApp hoy, o tienen una mitigación concreta. Por eso el estilo encaja.

**Por qué no un monolito modular:** el monolito modular, con el dominio arriba en los paquetes, tiene una ventaja real para ChambApp: cada issue del PC3 corresponde a un caso de uso, y con el dominio arriba todo su código quedaría en una sola carpeta. Se decidió conservar la partición técnica de la arquitectura de referencia del curso y recoger parte de esa ventaja con las subcarpetas por componente dentro de `handlers` (sección 3). La migración a monolito modular queda como una evolución posible.

**Qué nos haría cambiar de cuadrante:** que el grupo crezca y se divida por dominio, o que cambiar un caso de uso obligue a tocar demasiadas carpetas de primer nivel; en ese caso el paso sería el monolito modular. Pasar a un estilo distribuido solo se justificaría si un componente necesitara escalar por su cuenta, por ejemplo si las notificaciones de solicitudes (RF-03) llegaran a miles de prestadores por minuto.

## 3. Componentes lógicos

### Descubrimiento por actor y acción

Se usó el enfoque actor/acción porque ChambApp tiene cuatro actores con acciones muy distintas. El actor Tiempo representa lo que ocurre de forma automática.

| Actor | Acción primaria | Componente | Casos de uso |
|-------|-----------------|------------|--------------|
| Cliente | Crear su cuenta | Registro de clientes | CU-08 |
| Cliente, Prestador, Administrador | Iniciar sesión | Acceso | CU-09 |
| Prestador de Servicio | Registrar su perfil y su disponibilidad | Perfiles de prestador | CU-02, CU-14 |
| Administrador | Aprobar o rechazar perfiles | Verificación de prestadores | CU-10 |
| Administrador | Mantener categorías y tarifas | Catálogo de categorías | CU-11 |
| Cliente | Publicar una solicitud | Publicación de solicitudes | CU-01 |
| Prestador de Servicio | Responder con una tarifa | Respuesta a solicitudes | CU-03 |
| Cliente | Elegir y confirmar al prestador | Contratación | CU-04 |
| Cliente, Prestador | Seguir, completar o cancelar el servicio | Seguimiento del servicio | CU-05, CU-15 |
| Cliente | Calificar al prestador | Calificación | CU-06 |
| Cliente, Prestador | Consultar servicios pasados y comprobantes | Historial y comprobantes | CU-12, CU-13 |
| Cliente | Pagar con tarjeta o en efectivo | Pagos | CU-16 |
| Administrador | Consultar comisiones | Comisiones | CU-07 |
| Tiempo | Liquidar ganancias cada lunes | Liquidación semanal | CU-17 |

Los nombres dicen lo que cada componente hace. Se evitó a propósito un "Gestor de solicitudes" que reuniera publicación, respuesta, contratación y seguimiento: sería un componente basurero, con cuatro razones distintas para cambiar.

### Asignación en el código

Cada componente es una carpeta dentro de `handlers/commands` o `handlers/queries`. Por ejemplo, `handlers/commands/requests/` contiene el CU-01 y `handlers/commands/services/` contiene el CU-04, el CU-05 y el CU-15. Los lineamientos del backend tienen la tabla completa de componentes y carpetas.

### Vista lógica y acoplamiento

![Componentes lógicos](diagramas/componentes-logicos.png)

Fuente editable: [`diagramas/componentes-logicos.mmd`](diagramas/componentes-logicos.mmd).

Una flecha de A hacia B indica que A depende de B: un cambio en B puede obligar a cambiar A. Las flechas punteadas son suscripciones al evento de servicio completado (patrón Observer, ver más abajo).

**Los tres componentes más acoplados:**

| Componente | CA | CE | CT | Lectura |
|------------|----|----|----|---------|
| Perfiles de prestador | 4 | 1 | 5 | Dependen de él Acceso, Verificación, Respuesta a solicitudes y Liquidación. Un cambio en su interfaz puede afectar a cuatro componentes, así que sus operaciones deben ser estables desde el PC3. |
| Seguimiento del servicio | 4 | 1 | 5 | Es el centro del ciclo de vida del servicio. Se diseñó para que **sea consultado** por otros y no para que **conozca** a otros (ver el análisis siguiente). |
| Catálogo de categorías | 4 | 0 | 4 | No depende de nadie y cuatro componentes leen su tarifa o su comisión. Es el componente más estable del sistema. |

El acoplamiento total del sistema es **CT = 40**.

### Decisión: el seguimiento no debe "saber demasiado"

En la primera versión, Seguimiento del servicio, al completar un servicio, llamaba directamente a Pagos para cobrar, a Comisiones para registrar la comisión y a Historial y comprobantes para generar el comprobante:

| Versión | CE de Seguimiento | CA de Seguimiento | CT de Seguimiento | CT del sistema |
|---------|-------------------|-------------------|-------------------|----------------|
| Llamadas directas | 4 | 2 | 6 | 42 |
| Evento "servicio completado" (Observer) | 1 | 4 | 5 | 40 |

Con el patrón Observer, Seguimiento solo anuncia que el servicio se completó, y Pagos, Comisiones e Historial reaccionan por su cuenta. El acoplamiento total casi no baja (42 a 40): **el conocimiento no se eliminó, se redistribuyó** (Ley de Deméter). Lo que sí se ganó:

- Seguimiento ya no cambia cuando cambia la forma de cobrar o de calcular la comisión.
- Desapareció el ciclo entre Seguimiento e Historial, que antes dependían uno del otro.

**Lo que se pierde:** para entender todo lo que pasa al completar un servicio ya no basta con leer un solo componente; hay que buscar quién escucha el evento. Por eso los lineamientos del backend obligan a que cada suscriptor se llame como la reacción que produce.

## 4. Vista física

![Vista física](diagramas/vista-fisica.png)

Fuente editable: [`diagramas/vista-fisica.mmd`](diagramas/vista-fisica.mmd).

La forma física es de **tres niveles**: la presentación corre en el navegador, el flujo de trabajo y la persistencia en el servidor de aplicaciones, y los datos en el servidor de base de datos. Se eligió sobre dos niveles porque la interfaz web queda desacoplada del backend: una app móvil futura sería un cambio solo de presentación.

| Elemento | Despliegue |
|----------|------------|
| Frontend | Aplicación de una sola página que corre en el navegador y llama al backend por REST con JSON |
| Backend | Un único JAR de Spring Boot con todos los componentes lógicos. Incluye la tarea programada del cierre semanal (CU-17) |
| Base de datos | Una sola base PostgreSQL 16, que en desarrollo corre en un contenedor Docker. Su esquema se versiona con Liquibase |
| Procesador de pagos | En el PC3 es una implementación simulada del *provider*, dentro del mismo proceso. Un procesador real sería un sistema externo detrás de la misma interfaz |

## 5. Capas y clases de diseño

Cada solicitud baja por todas las capas y la respuesta sube por las mismas:

| Capa | Paquete | Estereotipo | Responsabilidad |
|------|---------|-------------|-----------------|
| Presentación | `api.controllers`, `api.request`, `api.responses` (y la vista en el frontend) | `<<boundary>>` | Recibir la petición HTTP, armar el `Command` o `Query` y traducir el `Result` a una respuesta HTTP. No tiene reglas de negocio |
| Flujo de trabajo | `handlers.commands`, `handlers.queries` | `<<control>>` | Un *handler* por caso de uso que coordina el flujo, aplica las reglas de negocio y delimita la transacción |
| Persistencia | `persistence.model`, `persistence.repositories` | `<<entity>>` | Entidades JPA con su estado, y repositorios de Spring Data que traducen objetos a tablas |
| Base de datos | PostgreSQL, con los *changesets* de `db/changelog` | | Guardar los datos y proteger las reglas que no deben depender del código |

Fuera de las capas quedan dos tipos de piezas:

- **Integraciones externas (`providers`):** no son una capa propia, porque una capa solo se justifica si la atraviesan todas las solicitudes, y con el procesador de pagos solo hablan el pago (CU-16) y la liquidación (CU-17). Son componentes del flujo de trabajo detrás de una interfaz, con estereotipo `<<boundary>>`, y solo los *handlers* los usan. Si en el futuro muchas solicitudes hablaran con sistemas externos, se justificaría una capa de integración.
- **Piezas transversales (`security`, `session`, `exception`):** autenticación JWT, sesión de la petición y excepciones de negocio para *rollback*. Participan en todas las solicitudes, pero no pertenecen a una sola capa.

### Subsistemas e interfaces

Cada caso de uso se ofrece como un **subsistema definido por su interfaz**. Por ejemplo, `PublishServiceRequestHandler` declara su `Command` (lo que recibe), su `Result` (todos los resultados posibles) y su único método `handle`. El controlador conoce solo esa interfaz, nunca la implementación ni la base de datos. De igual forma, los *handlers* conocen la interfaz `PaymentProcessorProvider` y no saben si el procesador es simulado o real.

### Casos de uso de frontera

| Caso | Cómo se resuelve |
|------|------------------|
| Configuración | Variables de ambiente leídas del archivo `.env` (base de datos, secreto del JWT, origen del frontend) |
| Arranque | Al iniciar, Liquibase aplica las migraciones pendientes antes de aceptar peticiones |
| Manejo de excepciones globales | Un único `GlobalExceptionHandler` traduce cualquier excepción no esperada a una respuesta `ErrorResponse` con el identificador de correlación de la sesión |
| Proceso automático | El cierre semanal del lunes a las 4:00 a. m. (CU-17) se inicia con una tarea programada, que es la frontera del actor Tiempo |

### Seguridad y sesión

- Las rutas `/api/public/**` son abiertas: salud, registro e inicio de sesión (incluido el registro del Prestador de Servicio, `POST /api/public/auth/register/service-provider`) y los catálogos de solo lectura que ese registro necesita: `GET /api/public/provinces` y `GET /api/public/service-categories` (ver [decisiones-de-diseno.md](../07-construccion/decisiones-de-diseno.md)).
- Las rutas `/api/private/**` exigen un JWT válido. Las subrutas `/api/private/client/**`, `/api/private/service-provider/**` y `/api/private/admin/**` exigen además el rol correspondiente (RS-03, punto 2).
- En cada petición, `JwtRequestFilter` construye una `Session` con el identificador, el correo, los roles y un identificador de correlación. Si no hay token válido, la sesión es anónima.
- Los controladores obtienen al usuario actual con `SessionContextHolder.getSession()`. Por eso el cliente que publica una solicitud nunca viaja en el cuerpo de la petición: se toma de la sesión.

## 6. Realización del caso de uso CU-01: Publicar solicitud de servicio

Se eligió el [CU-01](../03-casos-de-uso/CU-01-publicar-solicitud-de-servicio.md) porque recorre todas las capas, usa la sesión y toca las dos dependencias externas del backend: la base de datos y, cuando el pago es con tarjeta, el procesador de pagos ([CU-16](../03-casos-de-uso/CU-16-pagar-servicio.md)).

![Realización del CU-01](diagramas/realizacion-cu-01.png)

Fuente editable: [`diagramas/realizacion-cu-01.mmd`](diagramas/realizacion-cu-01.mmd).

| Capa | Clase | Estereotipo | Responsabilidad en el CU-01 | Pasos |
|------|-------|-------------|-----------------------------|-------|
| Frontend | Vista Publicar solicitud | `<<boundary>>` | Muestra el formulario del prototipo y la confirmación | 1, 2, 14 |
| Presentación | `PublishServiceRequestController` | `<<boundary>>` | Recibe `PublishServiceRequestRequest`, toma el cliente de la sesión, llama al *handler* y traduce cada `Result` a HTTP | 3, 4, 13 |
| Aplicación | `PublishServiceRequestHandler` y `PublishServiceRequestHandlerImpl` | `<<control>>` | Valida los campos, verifica que la categoría esté activa, pide la reserva cuando el pago es con tarjeta, crea la solicitud y la guarda en una sola transacción | 5, 7, 9, 10, 12 |
| Integraciones | `PaymentProcessorProvider` | `<<boundary>>` | Aprueba o rechaza la reserva por la tarifa máxima de la categoría | 7, 8 |
| Persistencia | `ServiceCategoryRepository` | | Busca la categoría activa | 5, 6 |
| Persistencia | `ServiceRequestEntity` | `<<entity>>` | Nace en estado "Pendiente" y copia la tarifa mínima, la máxima y la comisión vigentes, para que un cambio posterior de la categoría no la altere (RF-12) | 9 |
| Persistencia | `ServiceRequestRepository` | | Guarda la solicitud | 10, 11 |

Contrato del caso de uso, en un solo archivo:

```java
public interface PublishServiceRequestHandler {

    Result handle(Command command);

    record Command(UUID clientId, UUID categoryId, String location, String description,
                   PaymentMethod paymentMethod, UUID cardId) {
    }

    sealed interface Result {
        record Published(UUID serviceRequestId, BigDecimal minFee, BigDecimal maxFee) implements Result {
        }

        record InvalidFields(String... fields) implements Result {
        }

        record CategoryUnavailable(UUID categoryId) implements Result {
        }

        record HoldRejected() implements Result {
        }
    }
}
```

| Flujo | `Result` | Respuesta HTTP |
|-------|----------|----------------|
| Flujo principal | `Published` | `200 OK` con `ServiceRequestResponse` |
| FA-01: falta la categoría o la ubicación | `InvalidFields` | `400 Bad Request` con `ErrorResponse` y los campos que faltan |
| La categoría se desactivó mientras el cliente llenaba el formulario | `CategoryUnavailable` | `400 Bad Request` con `ErrorResponse` |
| CU-16, FA-01: el procesador rechaza la reserva | `HoldRejected` | `400 Bad Request` con `ErrorResponse`. No se guarda ninguna solicitud |
| FA-02 y FA-03: cambiar datos o cancelar | No llega al backend | Se resuelven en el frontend |

## 7. Estado de la configuración inicial

En el PC2, el backend implementa la estructura completa de paquetes, la sesión, la seguridad y el *endpoint* de prueba `GET /api/public/health`, que recorre las mismas capas que cualquier caso de uso:

| Capa | Clase |
|------|-------|
| Presentación | `api.controllers.HealthController` |
| Aplicación | `handlers.queries.health.GetHealthQuery` y su implementación |
| Persistencia | `persistence.model.ServiceCategoryEntity` y `persistence.repositories.ServiceCategoryRepository` |
| Base de datos | Tabla `service_categories`, creada por los *changesets* 1 y 2 de Liquibase y renombrada por el 3 |

La respuesta incluye la cantidad de categorías activas, lo que demuestra que el frontend llega al backend y el backend llega a la base de datos. Los pasos para levantarlo están en el [ambiente de desarrollo](../06-configuracion/ambiente-de-desarrollo.md).
