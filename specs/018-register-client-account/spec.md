# Feature Specification: CU-08 — Registrar cuenta de cliente

**Feature Branch**: `feature/CU-08-register-client`

**Created**: 2026-11-20

**Status**: Draft

**Issue**: [#18](https://github.com/JoelLoriaA/chambapp-if6100/issues/18)

**Input**: CU-08, RF-09 y `.feature` de CU-08 — una persona crea su cuenta de Cliente con nombre completo, teléfono, correo electrónico y contraseña.

**Fuentes**: [CU-08](../../docs/03-casos-de-uso/CU-08-registrar-cuenta-de-cliente.md) · [RF-09](../../docs/02-requerimientos/funcionales/RF-09-registrar-cuenta-de-cliente.md) · [escenarios](../../docs/04-pruebas/CU-08-registrar-cuenta-de-cliente.feature) · [RS-03](../../docs/02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md) (puntos 1, 3 y 5) · decisiones del grupo en el issue #34

## Alcance

**Incluye**:

- Que una persona sin sesión inicie el registro de una cuenta de Cliente indicando nombre completo, teléfono, correo electrónico y contraseña, y lo confirme (flujo principal del CU-08).
- La validación, al confirmar, de que los cuatro datos están completos (FA-01), de que la contraseña cumple el formato de RS-03 punto 3 (FA-02) y de que el correo y el teléfono no pertenecen a otra cuenta (FA-03).
- El descarte de lo ingresado cuando la persona cancela antes de confirmar (FA-04).
- La confirmación visible de la creación de la cuenta.
- El almacenamiento de la contraseña de forma que ninguna persona, incluido el Administrador de la Plataforma, pueda leerla (RS-03 punto 5).
- Dejar la cuenta habilitada para iniciar sesión (CU-09).

**No incluye**:

- Iniciar sesión, el bloqueo por intentos fallidos y la sesión: son CU-09 (RF-10). Esta funcionalidad solo ofrece al Cliente la opción de ir a iniciar sesión cuando el correo ya está en uso (FA-03).
- El registro de cuentas de Prestador de Servicio (CU-02) y la cuenta del Administrador de la Plataforma.
- Recuperar o cambiar la contraseña.
- El perfil de Cliente con datos adicionales: el CU-08 registra solo los cuatro datos del flujo principal.

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Crear la cuenta de Cliente con datos válidos (Priority: P1)

Andrea Chaves Rojas, que no tiene cuenta, abre la opción de crear una cuenta, indica su nombre completo, su teléfono y su correo electrónico, define su contraseña y confirma el registro. La cuenta queda registrada con los cuatro datos, habilitada para iniciar sesión, y Andrea ve la confirmación de su creación.

**Why this priority**: es el flujo principal del CU-08 y la precondición de todo lo demás: sin cuenta, el Cliente no puede publicar (CU-01) ni iniciar sesión (CU-09). RF-09 lo exige como criterio de aceptación.

**Independent Test**: registrarse con nombre "Andrea Chaves Rojas", teléfono "8000-0002", correo "andrea.chaves@correo.cr" y contraseña "Chamba2026" y comprobar que la cuenta existe con esos datos y que se ve la confirmación.

**Acceptance Scenarios**:

1. **Given** Andrea Chaves Rojas no tiene una cuenta registrada y no existe ninguna cuenta con el correo "andrea.chaves@correo.cr" ni con el teléfono "8000-0002", **When** indica el nombre completo "Andrea Chaves Rojas", el teléfono "8000-0002", el correo "andrea.chaves@correo.cr" y la contraseña "Chamba2026", y confirma el registro, **Then** la cuenta de Cliente queda registrada con el nombre "Andrea Chaves Rojas", el teléfono "8000-0002" y el correo "andrea.chaves@correo.cr", Andrea ve la confirmación de la creación de su cuenta y la contraseña "Chamba2026" no se puede leer en los datos almacenados de la cuenta.

---

### User Story 2 — Rechazar el registro cuando falta un dato obligatorio (Priority: P2)

Si falta el nombre completo, el teléfono, el correo electrónico o la contraseña, el sistema no registra la cuenta e informa cuál de los datos falta (FA-01).

**Why this priority**: es un criterio de aceptación explícito de RF-09 y protege la integridad de la cuenta; no impide que la historia 1 entregue valor sola.

**Independent Test**: confirmar el registro sin teléfono y comprobar que no se creó ninguna cuenta y que el sistema informa que falta el teléfono; repetir con cada uno de los otros tres datos.

**Acceptance Scenarios**:

1. **Given** Andrea Chaves Rojas no tiene una cuenta registrada e indicó el nombre completo "Andrea Chaves Rojas", el correo "andrea.chaves@correo.cr" y la contraseña "Chamba2026" pero no indicó ningún teléfono, **When** confirma el registro, **Then** el sistema no registra la cuenta y el sistema informa que falta el teléfono.

---

### User Story 3 — Rechazar una contraseña que no cumple el formato requerido (Priority: P2)

Si la contraseña tiene menos de 8 caracteres o no incluye al menos una letra y un número, el sistema no registra la cuenta e informa el formato que debe cumplir (FA-02, RS-03 punto 3).

**Why this priority**: requisito de seguridad explícito de RS-03; se entrega junto con la historia 1 porque ocurre en el mismo paso de confirmación.

**Independent Test**: confirmar el registro con la contraseña "chamba" y comprobar que no se creó ninguna cuenta y que el sistema informa el formato requerido.

**Acceptance Scenarios**:

1. **Given** Andrea Chaves Rojas no tiene una cuenta registrada e indicó el nombre completo "Andrea Chaves Rojas", el teléfono "8000-0002" y el correo "andrea.chaves@correo.cr", y definió la contraseña "chamba", **When** confirma el registro, **Then** el sistema no registra la cuenta y el sistema informa que la contraseña debe tener al menos 8 caracteres e incluir al menos una letra y un número.

---

### User Story 4 — Rechazar un correo o teléfono que ya pertenecen a otra cuenta (Priority: P3)

Si el correo electrónico o el teléfono ya pertenecen a otra cuenta, el sistema no registra la cuenta, informa que el dato ya está en uso y ofrece a la persona la opción de iniciar sesión (FA-03).

**Why this priority**: completa la unicidad que exige RF-09; depende de que existan cuentas, es decir, de la historia 1, y su núcleo es el mensaje y la opción de iniciar sesión.

**Independent Test**: registrar una cuenta con "andrea.chaves@correo.cr" y "8000-0002", intentar registrarse de nuevo con ese correo (o teléfono) y comprobar que no se crea una segunda cuenta, que se informa que el dato está en uso y que se ofrece iniciar sesión.

**Acceptance Scenarios**:

1. **Given** existe una cuenta registrada con el correo "andrea.chaves@correo.cr" y una persona indicó el nombre completo "Andrea Chaves Rojas", el teléfono "8000-0003", el correo "andrea.chaves@correo.cr" y la contraseña "Chamba2026", **When** confirma el registro, **Then** el sistema no registra la cuenta, el sistema informa que el correo electrónico ya está en uso y el sistema ofrece la opción de iniciar sesión.
2. **Given** existe una cuenta registrada con el teléfono "8000-0002" y una persona indicó el nombre completo "Andrea Chaves Rojas", el teléfono "8000-0002", el correo "andrea.nueva@correo.cr" y la contraseña "Chamba2026", **When** confirma el registro, **Then** el sistema no registra la cuenta, el sistema informa que el número de teléfono ya está en uso y el sistema ofrece la opción de iniciar sesión.

---

### User Story 5 — Descartar el registro cancelado (Priority: P3)

Si la persona cancela el registro antes de confirmarlo, no se registra ninguna cuenta y los datos ingresados se descartan (FA-04).

**Why this priority**: es un flujo alternativo sin persistencia; no cambia lo que se registra y no requiere trabajo de datos, pero cierra el caso de uso.

**Independent Test**: completar nombre y correo, cancelar y comprobar que no existe ninguna cuenta con ese correo y que el formulario quedó vacío.

**Acceptance Scenarios**:

1. **Given** Andrea Chaves Rojas no tiene una cuenta registrada e indicó el nombre completo "Andrea Chaves Rojas" y el correo "andrea.chaves@correo.cr", **When** cancela el registro, **Then** el sistema no registra ninguna cuenta y no existe ninguna cuenta con el correo "andrea.chaves@correo.cr".

---

### Edge Cases

- **Teléfono que ya pertenece a otra cuenta:** El sistema lo rechaza mostrando el mensaje "El número de teléfono ya está en uso" y ofrece la opción de iniciar sesión, igual que con el correo.
- **Datos de solo espacios en el nombre, teléfono o correo:** Se aplica `trim()` antes de validar. Si el resultado es una cadena vacía, se considera un dato faltante (FA-01). A la contraseña no se le aplica `trim`.
- **Formato del teléfono:** Se aceptan formatos con o sin guiones (ej. "8000-0002" o "80000002"). Se valida que al remover los guiones queden exactamente 8 dígitos. Se guarda normalizado (sin guiones) en la base de datos.
- **Formato del correo electrónico:** Se valida usando una expresión regular estándar (RFC 5322 simplificada) y se limita a un máximo de 254 caracteres.
- **Longitudes máximas:** Nombre completo 150 caracteres, Teléfono 20 caracteres, Correo electrónico 255 caracteres. La contraseña permite un máximo de 64 caracteres en el campo de entrada.
- **Contraseña con espacios en blanco:** Los espacios cuentan como caracteres normales para la longitud mínima de 8 y no se eliminan.
- **Dos registros simultáneos con el mismo correo:** El primero que se guarde tendrá éxito; el segundo será rechazado por la validación de unicidad (FA-03) mostrando el mensaje de correo en uso.
- **Una persona con la sesión ya iniciada abre el registro:** El flujo está diseñado para personas sin sesión. Si un usuario con sesión intenta acceder, el frontend debería redirigirlo a su pantalla principal.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema DEBE permitir que una persona sin sesión iniciada indique su nombre completo, su teléfono, su correo electrónico y una contraseña, y confirme el registro de una cuenta de Cliente (flujo principal, pasos 1 a 5).
- **FR-002**: Al confirmar, el sistema DEBE validar que los cuatro datos estén completos (nombre completo, teléfono, correo electrónico y contraseña) y NO DEBE registrar la cuenta cuando falta alguno, informando cuál falta (FA-01). La lista de campos obligatorios que se devuelve es un dato del `Result` (la constitución indica que FA-01 se modela como variante del `Result`), no una excepción.
- **FR-003**: El sistema DEBE validar que la contraseña tenga al menos 8 caracteres e incluya al menos una letra y un número, y NO DEBE registrar la cuenta cuando no cumpla, informando el formato requerido (FA-02, RS-03 punto 3).
- **FR-004**: El sistema DEBE validar que el correo electrónico y el teléfono no pertenezcan a otra cuenta, y NO DEBE registrar la cuenta cuando alguno ya esté en uso (flujo principal paso 6, FA-03, RF-09).
- **FR-005**: Cuando el correo electrónico o el teléfono ya están en uso, el sistema DEBE informarlo y ofrecer a la persona la opción de iniciar sesión (CU-09) (FA-03).
- **FR-006**: Todas las validaciones de FR-002, FR-003 y FR-004 DEBEN aplicarse al confirmar el registro, sin depender de que la pantalla las haya revisado (CU-08, flujo principal paso 6).
- **FR-007**: Al registrarse, la cuenta DEBE quedar con nombre completo, teléfono, correo electrónico y el rol Cliente, y habilitada para iniciar sesión (postcondición de éxito del CU-08).
- **FR-008**: El sistema DEBE mostrar al Cliente la confirmación de la creación de su cuenta (flujo principal paso 7).
- **FR-009**: La contraseña NO DEBE quedar almacenada ni entregarse en texto legible a ninguna persona, incluido el Administrador de la Plataforma (postcondición de éxito del CU-08, RS-03 punto 5).
- **FR-010**: Cuando la persona cancela el registro antes de confirmarlo, el sistema NO DEBE registrar ninguna cuenta y los datos ingresados DEBEN descartarse (FA-04).
- **FR-011**: Cuando el registro falla por FA-01 o FA-03, el sistema DEBE conservar lo ingresado para que la persona corrija el dato y vuelva a confirmar (FA-01 paso 3, FA-03 paso 3); en FA-02 la persona define una nueva contraseña y vuelve a confirmar (FA-02 pasos 3 y 4).
- **FR-012**: El servicio de registro DEBE ser accesible sin sesión iniciada, porque es uno de los únicos dos flujos, junto con el inicio de sesión, que RS-03 punto 1 deja abiertos a personas sin sesión.

### Key Entities

- **Cuenta de Cliente**: cuenta registrada por esta funcionalidad. Tiene nombre completo, teléfono, correo electrónico, rol Cliente y la contraseña guardada de forma que no se pueda leer. El correo electrónico es único por cuenta y el teléfono también debe identificar una sola cuenta (RF-09). Nace habilitada para iniciar sesión (CU-09).
- **Contraseña**: dato que la persona define al registrarse. No se guarda ni se muestra en texto legible (RS-03 punto 5); su formato lo describe RS-03 punto 3.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Un Cliente completa el registro con datos válidos en menos de 2 minutos desde que abre la opción de crear una cuenta.
- **SC-002**: El 100% de los intentos de registro a los que les falta el nombre completo, el teléfono, el correo electrónico o la contraseña no crean ninguna cuenta e informan cuál de los datos falta.
- **SC-003**: El 100% de los intentos con una contraseña de menos de 8 caracteres o sin al menos una letra y un número no crean ninguna cuenta e informan el formato requerido.
- **SC-004**: El 100% de los intentos con un correo electrónico o un teléfono que ya pertenecen a otra cuenta no crean una segunda cuenta, informan que el dato está en uso y ofrecen iniciar sesión.
- **SC-005**: El 100% de los registros cancelados no dejan ninguna cuenta creada.
- **SC-006**: En ninguna cuenta registrada es posible leer la contraseña en texto legible, en ninguna consulta ni pantalla, incluida la del Administrador de la Plataforma.
- **SC-007**: Toda cuenta recién registrada puede iniciar sesión con su correo electrónico y su contraseña.

## Preguntas y decisiones del análisis

Todas las preguntas abiertas han sido resueltas por el equipo técnico siguiendo las mejores prácticas de la industria (OWASP, NIST) y las reglas de la arquitectura del proyecto.

### Decisiones Resueltas (Análisis Técnico y de Negocio)

1. **Teléfono en uso:** Se rechaza el registro con un nuevo `ErrorCode` (2004 `PHONE_ALREADY_IN_USE`) y se ofrece iniciar sesión, igual que con el correo.
2. **Campos vacíos:** Se aplica `trim()` a nombre, teléfono y correo antes de validar. Si tras el `trim()` quedan vacíos, se consideran campos faltantes (`MissingField`). A la contraseña NO se le aplica `trim`.
3. **Formato de teléfono:** Se aceptan formatos con o sin guiones (ej. 8000-0002 o 80000002). Se valida que al quitar los guiones queden exactamente 8 dígitos. Se normaliza (sin guiones) antes de guardar.
4. **Formato de correo:** Se usa una expresión regular estándar (RFC 5322 simplificada) y se valida que no supere los 254 caracteres.
5. **Longitudes:** Nombre 150 caracteres, Teléfono 20 caracteres, Correo 255 caracteres, Contraseña campo de entrada 64 caracteres.
6. **Espacios en contraseña:** Cuentan como caracteres normales. No se aplica `trim` a la contraseña.
7. **Preparación de FA-02:** `lineamientos-backend.md` ya modela el resultado esperado y la respuesta HTTP.
8. **Cancelar:** Cancela el Cliente en la pantalla, sin confirmar; no se envía nada al servidor, así que no se registra ninguna cuenta y el formulario se vacía (FA-04).

## Assumptions

- La persona registrada queda con rol **Cliente**; esta funcionalidad no registra Prestadores de Servicio (CU-02) ni el Administrador de la Plataforma.
- La sesión y el inicio de sesión pertenecen a CU-09; esta funcionalidad solo deja la cuenta lista para usarse en CU-09 y ofrece la opción de ir a iniciar sesión en FA-03.
- La recuperación o el cambio de contraseña quedan fuera del alcance de este entregable, igual que en el CU-08.
- La contraseña nunca sale del servidor: ni la confirmación del registro ni ninguna consulta la devuelven (RS-03 punto 5).
- El CU-08 no dice qué debe hacer una persona con la sesión iniciada que abre el registro; se supone que el flujo está pensado para personas sin sesión (precondición del CU-08).
- Los textos de error que se muestran al Cliente son los mensajes en español de los códigos de error del backend, como manda la constitución; el formato exacto de esas frases no está escrito en los documentos.
- La cuenta de demostración que usan CU-01 y CU-09 no se crea por este flujo.