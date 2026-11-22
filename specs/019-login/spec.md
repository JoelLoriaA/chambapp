# Feature Specification: CU-09 — Iniciar sesión

**Feature Branch**: `feature/CU-09-login`

**Created**: 2026-11-20

**Status**: Draft

**Input**: CU-09 Iniciar sesión (issue #19) — correo electrónico y contraseña para los roles Cliente, Prestador de Servicio y Administrador.

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Inicio de sesión exitoso (Priority: P1)

Cualquier usuario con cuenta registrada (Cliente, Prestador de Servicio o Administrador de la Plataforma) ingresa su correo electrónico y contraseña correctos y obtiene acceso a las funciones exclusivas de su rol.

**Why this priority**: Sin inicio de sesión ninguna otra función del sistema es accesible. Es la puerta de entrada obligatoria para todos los actores (RS-03 punto 1).

**Independent Test**: Puede probarse completamente ingresando credenciales válidas de cada rol y verificando que el sistema muestra solo las funciones correspondientes.

**Acceptance Scenarios**:

1. **Given** Andrea Chaves tiene cuenta de Cliente con correo "andrea.chaves@correo.cr", contraseña "Chamba2026" y 2 intentos fallidos registrados, **When** ingresa esas credenciales y confirma, **Then** la sesión queda iniciada, el contador de intentos fallidos vuelve a cero, y Andrea ve las funciones del Cliente sin acceso a las del Administrador ni del Prestador.

2. **Given** existe el Administrador de la Plataforma con cuenta creada en la puesta en marcha del sistema, **When** ingresa sus credenciales correctas, **Then** la sesión queda iniciada y el Administrador ve únicamente las funciones de su rol.

---

### User Story 2 — Rechazo de credenciales inválidas con protección de identidad (Priority: P1)

Cuando el correo electrónico no existe en el sistema o la contraseña no coincide, el sistema rechaza el intento sin revelar cuál de los dos datos es incorrecto.

**Why this priority**: Requisito de seguridad de RF-10 y RS-03. Revelar cuál campo es incorrecto facilitaría ataques de enumeración de cuentas.

**Independent Test**: Puede probarse ingresando un correo inexistente y, por separado, una contraseña incorrecta con correo válido; el mensaje de rechazo debe ser idéntico en ambos casos.

**Acceptance Scenarios**:

1. **Given** Andrea tiene cuenta con correo "andrea.chaves@correo.cr" y contraseña "Chamba2026", **When** ingresa la contraseña "Chamba2025", **Then** el sistema no inicia la sesión, muestra un mensaje genérico que no indica cuál de los dos datos es incorrecto, y el contador de intentos fallidos sube a 1.

2. **Given** no existe ninguna cuenta con el correo "nadie@correo.cr", **When** alguien ingresa ese correo con cualquier contraseña, **Then** el sistema muestra el mismo mensaje genérico que en el caso anterior.

---

### User Story 3 — Bloqueo de cuenta tras cinco intentos fallidos consecutivos (Priority: P1)

Después de cinco intentos fallidos consecutivos, la cuenta queda bloqueada durante 15 minutos. Mientras está bloqueada, el sistema rechaza cualquier intento de inicio de sesión, aunque la contraseña sea correcta, e informa el tiempo restante para el desbloqueo.

**Why this priority**: Requisito explícito de RS-03 punto 4. Protege las cuentas de ataques de fuerza bruta.

**Independent Test**: Puede probarse acumulando 5 intentos fallidos sobre una cuenta y verificando el bloqueo, y luego intentando con la contraseña correcta durante el período de bloqueo y después de que expire.

**Acceptance Scenarios**:

1. **Given** la cuenta tiene 4 intentos fallidos consecutivos registrados y son las 9:00 a.m., **When** ocurre el quinto intento fallido consecutivo, **Then** la cuenta queda bloqueada hasta las 9:15 a.m. y el sistema informa que la cuenta está bloqueada con 15 minutos restantes.

2. **Given** la cuenta de Andrea está bloqueada hasta las 9:15 a.m. y son las 9:05 a.m., **When** Andrea ingresa la contraseña correcta, **Then** el sistema no inicia la sesión e informa que faltan 10 minutos para el desbloqueo.

3. **Given** la cuenta de Andrea estuvo bloqueada hasta las 9:15 a.m. y ya son las 9:16 a.m., **When** Andrea ingresa las credenciales correctas, **Then** la sesión inicia normalmente.

---

### User Story 4 — Inicio de sesión de Prestador de Servicio con perfil no activo (Priority: P2)

Un Prestador de Servicio cuyo perfil esté en estado "Pendiente de verificación" o "Rechazado" puede iniciar sesión. El sistema le muestra el estado de su perfil y, si fue rechazado, el motivo. No le muestra solicitudes disponibles mientras su perfil no esté en estado "Activo".

**Why this priority**: Permite al Prestador conocer el estado de su verificación, pero protege la integridad del servicio impidiendo que opere antes de ser verificado (CU-10).

**Independent Test**: Puede probarse con un perfil pendiente de verificación y otro rechazado; en ambos casos la sesión inicia, se muestra el estado/motivo, y no aparecen solicitudes disponibles.

**Acceptance Scenarios**:

1. **Given** Mario Solís tiene perfil de Prestador de Servicio en estado "Pendiente de verificación" y existe la solicitud SOL-0231 en su categoría y zona, **When** Mario inicia sesión con credenciales correctas, **Then** la sesión queda iniciada, Mario ve el estado "Pendiente de verificación" y no ve la solicitud SOL-0231.

2. **Given** Daniela Rojas tiene perfil de Prestador de Servicio en estado "Rechazado" con motivo "La fotografía del documento de identidad no es legible", **When** Daniela inicia sesión con credenciales correctas, **Then** la sesión queda iniciada, Daniela ve el estado "Rechazado" con el motivo indicado y no ve solicitudes disponibles.

---

### Edge Cases

- Al expirar el bloqueo de 15 minutos, el contador de intentos fallidos se reinicia a cero, independientemente de si el siguiente intento es exitoso o no. Un intento fallido inmediatamente después del desbloqueo contará como el primer intento de una nueva secuencia.
- ¿Qué ocurre si se abren sesiones simultáneas desde distintos dispositivos con la misma cuenta? Los documentos no restringen ni autorizan las sesiones simultáneas.
- Un intento fallido sobre una cuenta que no existe (correo inexistente) no tiene cuenta a la cual incrementar el contador; el sistema simplemente rechaza sin registrar intento sobre ninguna cuenta.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema debe permitir que un usuario ingrese su correo electrónico y contraseña para iniciar sesión.
- **FR-002**: El sistema debe verificar que el correo electrónico pertenezca a una cuenta registrada, que la cuenta no esté bloqueada, y que la contraseña coincida.
- **FR-003**: El sistema debe rechazar el inicio de sesión cuando los datos son incorrectos, sin indicar cuál de los dos es incorrecto.
- **FR-004**: El sistema debe registrar cada intento fallido consecutivo sobre la cuenta indicada.
- **FR-005**: El sistema debe bloquear una cuenta durante 15 minutos al acumular 5 intentos fallidos consecutivos.
- **FR-006**: El sistema debe rechazar el inicio de sesión en una cuenta bloqueada —incluso con la contraseña correcta— e informar el tiempo restante para el desbloqueo.
- **FR-007**: El sistema debe reiniciar el contador de intentos fallidos al iniciar sesión exitosamente.
- **FR-008**: El sistema debe iniciar la sesión de un Prestador de Servicio con perfil "Pendiente de verificación" o "Rechazado", mostrándole el estado del perfil y el motivo de rechazo cuando corresponda.
- **FR-009**: El sistema no debe mostrar solicitudes disponibles a un Prestador de Servicio cuyo perfil no esté en estado "Activo".
- **FR-010**: Al iniciar sesión, el sistema debe mostrar únicamente las funciones del rol de la cuenta autenticada, sin acceso a funciones de otros roles.
- **FR-011**: Las acciones que el usuario realice después de iniciar sesión deben quedar asociadas a su cuenta.
- **FR-012**: La cuenta del Administrador de la Plataforma debe existir desde la puesta en marcha del sistema, con su contraseña configurada mediante un parámetro de entorno externo al código.
- **FR-013**: La duración de una sesión debe ser configurable mediante un parámetro del sistema sin requerir cambios en el código.

### Key Entities

- **Cuenta de usuario**: Tiene un correo electrónico único, una contraseña (nunca almacenada ni entregada en texto legible), un rol (Cliente, Prestador de Servicio o Administrador de la Plataforma), un contador de intentos fallidos consecutivos, y un estado de bloqueo con marca de tiempo de desbloqueo cuando aplica.
- **Sesión**: Período durante el cual un usuario autenticado puede operar en el sistema. Tiene una duración configurable y queda asociada a la cuenta autenticada.
- **Perfil de Prestador de Servicio**: Entidad vinculada a la cuenta del Prestador con estado ("Pendiente de verificación", "Activo" o "Rechazado") y motivo de rechazo cuando aplica.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Un usuario con credenciales válidas puede completar el inicio de sesión en menos de 5 segundos bajo condiciones normales de uso.
- **SC-002**: El 100% de los intentos con credenciales incorrectas reciben el mismo mensaje genérico, independientemente de si el error está en el correo o en la contraseña.
- **SC-003**: El 100% de los intentos sobre una cuenta bloqueada son rechazados, incluso cuando la contraseña es correcta.
- **SC-004**: Una cuenta queda bloqueada automáticamente al acumularse el quinto intento fallido consecutivo en el 100% de los casos.
- **SC-005**: Después de iniciar sesión, el usuario accede únicamente a las funciones de su rol sin posibilidad de acceder a funciones de otros roles.
- **SC-006**: El tiempo de bloqueo informado al usuario tiene una diferencia menor a 1 minuto respecto al tiempo real restante.

## Assumptions

- La recuperación de contraseña queda fuera del alcance de este entregable, según lo indica explícitamente el CU-09.
- La contraseña del Administrador se configura mediante una variable de entorno antes de la puesta en marcha del sistema (decisión #47); su cuenta no se crea a través del flujo de registro.
- La duración de la sesión se define en el archivo de configuración del sistema (decisiones #57 y #58); el valor por defecto concreto no está especificado en los documentos de requerimientos.
- Se asume que las sesiones simultáneas desde distintos dispositivos están permitidas, ya que los documentos no las restringen.
- Un Prestador de Servicio en estado "Activo" accede a todas las funciones de su rol sin restricciones adicionales al inicio de sesión.
- El contador de intentos fallidos se reinicia a cero tanto al expirar el bloqueo de 15 minutos como tras un inicio de sesión exitoso (decisión acordada con el equipo).
- Un intento fallido sobre un correo que no pertenece a ninguna cuenta no incrementa ningún contador (no hay cuenta a la cual imputarlo) y recibe el mismo mensaje genérico.
- La contraseña no se almacena ni se entrega en texto legible a ninguna persona, incluido el Administrador de la Plataforma (RS-03 punto 5).
