# Especificación de la funcionalidad: CU-02 — Registrar perfil de prestador

**Rama**: `feature/CU-02-register-provider`

**Creada**: 2026-11-22

**Estado**: Borrador

**Issue**: [#12](https://github.com/JoelLoriaA/chambapp-if6100/issues/12)

**Responsable**: Emanuel

**Fuentes**: [CU-02](../../docs/03-casos-de-uso/CU-02-registrar-perfil-de-prestador.md) · [RF-02](../../docs/02-requerimientos/funcionales/RF-02-registrar-perfil-de-prestador.md) · [RF-03](../../docs/02-requerimientos/funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md) · [RS-03](../../docs/02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md) · [escenarios CU-02](../../docs/04-pruebas/CU-02-registrar-perfil-de-prestador.feature) · [FA-04 del CU-09](../../docs/03-casos-de-uso/CU-09-iniciar-sesion.md) · [brechas](../../docs/07-construccion/brechas-de-requerimientos.md) (5 y 6) · decisiones del issue #34 y decisiones del grupo para esta rama (ver Supuestos)

## Alcance

**Incluye**:

- El registro **público** de un Prestador de Servicio: una persona sin cuenta indica nombre completo, número de identificación (cédula física), teléfono, correo electrónico, contraseña, cuenta bancaria (IBAN de Costa Rica), una o más categorías y uno o más cantones de cobertura, y confirma (flujo principal, pasos 1 a 10).
- La creación, en una sola operación, de la cuenta de acceso (rol Prestador de Servicio, con nombre, teléfono, correo y contraseña protegida) y del perfil en estado "Pendiente de verificación". Si algo falla no queda ninguna de las dos.
- Las validaciones del CU-02: datos obligatorios (FA-01), identificación y correo ya registrados (FA-02), más las del CU-08 para la cuenta (contraseña de RS-03, teléfono de 8 dígitos, formato de correo, correo y teléfono únicos), el formato de la cédula y el formato del IBAN.
- El abandono del registro antes de confirmar (FA-04): la pantalla descarta lo ingresado y no se guarda nada.
- Mostrar las categorías activas y los cantones del catálogo en el formulario público.
- **La regla de coincidencia del RF-03** (cierra el #45 y la brecha 6): una solicitud le llega a un prestador si su perfil está "Activo", la categoría de la solicitud está entre sus categorías y el cantón de la solicitud está entre sus cantones de cobertura. Se aplica a la lista de solicitudes disponibles y al detalle, la respuesta y el descarte del CU-03 (un prestador que no cumple recibe "La solicitud ya no está disponible").
- Lo mínimo del FA-04 del CU-09: el prestador con perfil "Pendiente de verificación" o "Rechazado" ve el estado de su perfil al entrar (y el motivo del rechazo, cuando exista) y no ve solicitudes disponibles. El perfil guarda un motivo de rechazo opcional para poder mostrarlo.
- Datos de demostración: un perfil "Activo" para `jorge.brenes@correo.cr` (categoría "Reparación de urgencia"; cantones Paraíso, Oreamuno y Turrialba), para no romper los demos de CU-03 y CU-04.
- Un enlace "Registrarme como prestador" desde la pantalla de inicio de sesión, igual que el de `/register` del CU-08.

**No incluye**:

- Las fotografías del documento de identidad y de perfil (FA-03 del CU-02): **diferidas**. No se piden ni se guardan (decisión 6; brecha 12).
- La disponibilidad horaria: queda para el CU-14 (brecha 5); no se pide ni se guarda y no es obligatoria.
- La cédula de residencia (DIMEX) y otros tipos de identificación: **diferidos**; solo cédula física de 9 dígitos.
- La lista de pendientes del Administrador, la aprobación y el rechazo del perfil (CU-10): el motivo de rechazo lo llena el CU-10. Este caso de uso solo lo guarda y lo muestra.
- Editar el perfil, corregir un perfil rechazado o volver a solicitar la verificación.
- Que el prestador cambie su cuenta bancaria, categorías o cantones después del registro.
- Cambios al registro de Cliente (CU-08): `RegisterClientAccountHandlerImpl` no se modifica.
- Validar el dígito de control del IBAN o consultar al banco: solo el formato.
- El filtro por saldo pendiente mayor a ₡30 000 (CU-17, diferido) y la comprobación del horario al contratar (CU-14, brecha 5).
- Notificaciones push o por correo (decisión 4e del issue #34).
- Que el CU-04 (contratar) verifique el estado del perfil: se contrata entre las respuestas, y una respuesta solo puede existir si el prestador cumplió la regla de coincidencia al responder.

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia de usuario 1 — Registrar el perfil con datos válidos (Prioridad: P1)

Mario Solís Vega, que no tiene cuenta, abre el registro de prestador, indica sus datos, su cuenta bancaria, una categoría y los cantones donde trabaja, y confirma. Queda con una cuenta para iniciar sesión y un perfil "Pendiente de verificación"; se le informa que recibirá solicitudes cuando el Administrador apruebe su perfil.

**Por qué esta prioridad**: es el flujo principal del CU-02 y la precondición de CU-03, CU-10 y CU-14; sin perfiles no hay a quién mostrarle solicitudes (RF-02, RF-03).

**Prueba independiente**: registrar a Mario con datos válidos, comprobar que existe la cuenta y el perfil "Pendiente de verificación", e iniciar sesión con su correo y contraseña.

**Escenarios de aceptación**:

1. **Dado** que Mario Solís Vega no tiene cuenta y existe la categoría activa "Flete", **cuando** indica su nombre, la cédula "1-0000-0003", el teléfono "8000-0004", el correo "mario.solis@correo.cr", la contraseña "Fletes2026", el IBAN de su cuenta, la categoría "Flete" y los cantones Cartago y Paraíso, y confirma, **entonces** queda registrada su cuenta de Prestador de Servicio y su perfil en estado "Pendiente de verificación".
2. **Dado** que Mario se registró, **cuando** se informa el resultado, **entonces** se le dice que recibirá solicitudes cuando el Administrador de la Plataforma apruebe su perfil, y la cuenta bancaria se muestra solo con sus últimos 4 dígitos.
3. **Dado** que Mario se registró con la cédula escrita con guiones, **cuando** se consulta el perfil, **entonces** la cédula quedó guardada sin guiones ("100000003").
4. **Dado** que Mario se registró, **cuando** inicia sesión con "mario.solis@correo.cr" y "Fletes2026", **entonces** la sesión queda iniciada con el rol Prestador de Servicio.
5. **Dado** que Mario se registró y existe una solicitud pendiente de "Flete" en Cartago, **cuando** Mario abre sus solicitudes disponibles, **entonces** no ve ninguna, porque su perfil no está "Activo".
6. **Dado** que el registro se interrumpe por un error después de crear la cuenta, **cuando** el sistema responde, **entonces** no queda la cuenta sin perfil ni el perfil sin cuenta.
7. **Dado** que Mario eligió varias categorías y varios cantones, **cuando** se registra, **entonces** el perfil queda con todos ellos, sin duplicados aunque se repitan en el envío.

---

### Historia de usuario 2 — Datos obligatorios y formatos (Prioridad: P1)

El sistema no registra nada si falta un dato obligatorio (FA-01) o si un dato tiene un formato inválido, e informa cuál.

**Por qué esta prioridad**: es criterio de aceptación de RF-02 y protege los datos que luego usan la verificación (CU-10) y la liquidación (CU-17).

**Prueba independiente**: confirmar con cada dato faltante y con cada formato inválido y comprobar que no se crea cuenta ni perfil.

**Escenarios de aceptación**:

1. **Dado** que Mario completó todo menos la cuenta bancaria, **cuando** confirma, **entonces** no se registra nada y se informa que falta la cuenta bancaria.
2. **Dado** que falta el nombre completo, la identificación, el teléfono, el correo, la contraseña, la categoría o la zona de cobertura, **cuando** confirma, **entonces** no se registra nada y se informa cuál falta.
3. **Dado** que la contraseña tiene menos de 8 caracteres o no tiene una letra o un número, **cuando** confirma, **entonces** no se registra nada y se informa el formato de la contraseña (mismo mensaje del CU-08).
4. **Dado** que el teléfono no tiene 8 dígitos, **cuando** confirma, **entonces** se rechaza con el mismo mensaje del CU-08.
5. **Dado** que el correo no tiene formato válido, **cuando** confirma, **entonces** se rechaza con el mismo mensaje del CU-08.
6. **Dado** que la cédula no tiene 9 dígitos (con o sin guiones), **cuando** confirma, **entonces** se rechaza e informa que debe tener 9 dígitos.
7. **Dado** que el IBAN no es "CR" seguido de 20 dígitos, **cuando** confirma, **entonces** se rechaza e informa el formato.
8. **Dado** que una categoría elegida no existe o está desactivada, **cuando** confirma, **entonces** se rechaza e informa que la categoría no está disponible.
9. **Dado** que un cantón elegido no existe en el catálogo, **cuando** confirma, **entonces** se rechaza e informa que la ubicación no es válida.
10. **Dado** que se rechazó el registro, **cuando** se consulta la base, **entonces** no existe ninguna cuenta ni perfil con esos datos.

---

### Historia de usuario 3 — Identificación, correo o teléfono ya registrados (Prioridad: P1)

El sistema no registra el perfil si la identificación, el correo o el teléfono ya pertenecen a otro registro (FA-02), e informa cuál.

**Por qué esta prioridad**: criterio de aceptación de RF-02; evita perfiles duplicados.

**Prueba independiente**: registrar a Pablo con la cédula de Jorge, con el correo de Jorge y con el teléfono de Jorge, y comprobar que no se crea nada.

**Escenarios de aceptación**:

1. **Dado** que Jorge Brenes tiene un perfil con la identificación "1-0000-0001", **cuando** Pablo Jiménez Arce intenta registrarse con esa identificación y el correo "pablo.jimenez@correo.cr", **entonces** no se registra nada y se informa que el número de identificación ya está registrado.
2. **Dado** que la cédula de Jorge se registró sin guiones, **cuando** Pablo la escribe con guiones, **entonces** también se detecta como ya registrada.
3. **Dado** que ya existe una cuenta con el correo "jorge.brenes@correo.cr", **cuando** Pablo lo usa, **entonces** se rechaza con el mensaje de correo ya en uso del CU-08; si el correo es de una cuenta de Cliente, también se rechaza.
4. **Dado** que ya existe una cuenta con el mismo teléfono, **cuando** Pablo lo usa, **entonces** se rechaza con el mensaje de teléfono ya en uso del CU-08.
5. **Dado** que se rechazó por duplicado, **cuando** el mensaje se muestra, **entonces** no revela a quién pertenece el dato.

---

### Historia de usuario 4 — Prestador pendiente o rechazado ve su estado y no ve solicitudes (Prioridad: P1)

Al iniciar sesión, un prestador con perfil "Pendiente de verificación" o "Rechazado" ve el estado de su perfil (y el motivo si fue rechazado) y no ve solicitudes disponibles (FA-04 del CU-09). Un prestador "Activo" las ve según la regla de coincidencia.

**Por qué esta prioridad**: sin ella un prestador sin verificar vería solicitudes, contra RF-03 y RF-02.

**Prueba independiente**: iniciar sesión como Mario (pendiente) y como un prestador con perfil rechazado, y como Jorge (activo), y comparar pantallas y listas.

**Escenarios de aceptación**:

1. **Dado** que Mario tiene su perfil "Pendiente de verificación", **cuando** inicia sesión, **entonces** ve que su perfil está en ese estado y no ve el acceso a solicitudes disponibles.
2. **Dado** que existe la solicitud SOL-0231 "Pendiente" en la categoría y la zona de Mario, **cuando** Mario consulta las solicitudes disponibles por cualquier vía, **entonces** no ve SOL-0231.
3. **Dado** que un perfil está "Rechazado" con el motivo "La fotografía del documento de identidad no es legible", **cuando** su dueña inicia sesión, **entonces** ve el estado "Rechazado" con ese motivo y no ve solicitudes disponibles.
4. **Dado** que un perfil está "Rechazado" sin motivo guardado, **cuando** su dueña inicia sesión, **entonces** ve el estado "Rechazado" sin motivo y sin error.
5. **Dado** que Jorge tiene el perfil "Activo" de demostración, **cuando** inicia sesión, **entonces** ve su estado "Activo" y el acceso a solicitudes disponibles.
6. **Dado** que un prestador pendiente abre por su dirección el detalle de una solicitud, intenta responderla o descartarla, **entonces** se informa que la solicitud ya no está disponible y no se registra nada.

---

### Historia de usuario 5 — La solicitud solo llega a quien coincide (Prioridad: P1)

Un prestador "Activo" ve únicamente las solicitudes de sus categorías y de sus cantones de cobertura (RF-03). Esto reemplaza la regla temporal del CU-03.

**Por qué esta prioridad**: cierra la brecha 6 y el #45; es la razón de ser de la categoría y la zona del perfil.

**Prueba independiente**: con Jorge (Reparación de urgencia; Paraíso, Oreamuno y Turrialba) y solicitudes de distintas categorías y cantones, comprobar qué ve cada uno.

**Escenarios de aceptación**:

1. **Dado** que SOL-0217 es de "Reparación de urgencia" en Paraíso, **cuando** Jorge (activo) abre sus solicitudes disponibles, **entonces** la ve.
2. **Dado** que la solicitud es de "Flete" en Paraíso, **cuando** Jorge abre su lista, **entonces** no la ve, porque la categoría no está entre las suyas.
3. **Dado** que la solicitud es de "Reparación de urgencia" en Cartago (cantón central), **cuando** Jorge abre su lista, **entonces** no la ve, porque el cantón no está entre los suyos.
4. **Dado** que Jorge no la ve por la regla, **cuando** abre su detalle por la dirección, intenta responderla o descartarla, **entonces** se informa que la solicitud ya no está disponible y no se registra nada.
5. **Dado** que Jorge ya respondió una solicitud, **cuando** la abre por su dirección, **entonces** sigue viendo su respuesta (FA-04 del CU-03 prevalece, ver Supuestos).
6. **Dado** que otro prestador activo cumple la regla, **cuando** abre su lista, **entonces** ve la solicitud aunque Jorge la haya descartado.
7. **Dado** que se publica una solicitud nueva que cumple la regla para Jorge, **cuando** pasan unos segundos con su lista abierta, **entonces** la lista la muestra sin recargar (aviso del CU-03, sin cambios).
8. **Dado** que se mantienen los demos 013-02 (Turrialba) y 014-04 (Paraíso), **cuando** se prueba CU-03 y CU-04 con Jorge, **entonces** siguen funcionando.

---

### Historia de usuario 6 — Abandonar el registro (Prioridad: P3)

Si el prestador cancela antes de confirmar, no se guarda nada (FA-04).

**Por qué esta prioridad**: flujo alternativo del CU-02; no bloquea el resto.

**Prueba independiente**: llenar parte del formulario, cancelar y comprobar que no existe cuenta ni perfil.

**Escenarios de aceptación**:

1. **Dado** que Mario llenó su nombre, su identificación y la categoría, **cuando** cancela, **entonces** no existe ninguna cuenta ni perfil de Mario y el formulario queda vacío.
2. **Dado** que cancela, **cuando** vuelve al inicio de sesión, **entonces** puede iniciar un registro nuevo sin datos anteriores.

---

### Casos límite

- Dos registros a la vez con la misma cédula, el mismo correo o el mismo teléfono: solo uno se completa; el otro no deja cuenta ni perfil a medias (la base protege la unicidad).
- Un correo en mayúsculas o con espacios al inicio o al final cuenta como el mismo correo (se guarda en minúsculas y sin espacios, como en el CU-08).
- El teléfono se acepta con o sin guion y se guarda sin guion (como en el CU-08).
- La cédula se acepta con o sin guiones y se guarda sin guiones; el IBAN se acepta con o sin espacios y se guarda completo y en mayúsculas.
- Categorías o cantones repetidos en el envío cuentan una sola vez.
- Una categoría desactivada después del registro no cambia el perfil guardado; el perfil conserva la categoría.
- Si todas las categorías están desactivadas, no se puede completar el registro (precondición del CU-02).
- Una persona que ya tiene cuenta de Cliente con el mismo correo no puede registrar un perfil de prestador con ese correo; una cuenta tiene un solo rol.
- Ninguna respuesta, lista o pantalla muestra la contraseña ni la cuenta bancaria completa; solo los últimos 4 dígitos.
- Las rutas de prestador (lista, detalle, respuesta, descarte y perfil) las ve solo un usuario con sesión y rol Prestador de Servicio.
- Un prestador con perfil "Activo" que pierde esa condición (por ejemplo, un futuro rechazo) deja de ver solicitudes nuevas de inmediato, pero conserva sus respuestas ya enviadas.
- Un prestador sin perfil (cuenta de prestador anterior a esta funcionalidad y sin datos de demostración) no ve solicitudes ni su estado; se le informa que no tiene perfil.

## Requisitos *(obligatorio)*

### Requisitos funcionales

- **FR-001**: El sistema DEBE permitir, sin sesión, registrar un Prestador de Servicio con nombre completo, número de identificación, teléfono, correo electrónico, contraseña, cuenta bancaria, una o más categorías y uno o más cantones de cobertura.
- **FR-002**: El sistema DEBE crear, en una sola operación, la cuenta (rol Prestador de Servicio, con nombre completo, teléfono, correo y contraseña protegida de forma que nadie pueda leerla, RS-03 punto 5) y el perfil en estado "Pendiente de verificación". Si falla cualquier parte, NO DEBE quedar ninguna de las dos.
- **FR-003**: El sistema NO DEBE registrar nada si falta el nombre completo, la identificación, el teléfono, el correo, la contraseña, la cuenta bancaria, la categoría o la zona de cobertura, e DEBE informar cuál falta (FA-01).
- **FR-004**: La contraseña DEBE tener al menos 8 caracteres e incluir al menos una letra y un número (RS-03 punto 3), con el mismo mensaje del CU-08.
- **FR-005**: El teléfono DEBE tener 8 dígitos (se acepta con guion y se guarda sin él) y el correo DEBE tener un formato válido (se guarda sin espacios y en minúsculas), con los mismos mensajes del CU-08.
- **FR-006**: El correo y el teléfono DEBEN ser únicos entre todas las cuentas, incluidas las de Cliente, con los mismos mensajes del CU-08; el mensaje NO DEBE revelar a quién pertenece el dato.
- **FR-007**: La identificación DEBE ser una cédula física de 9 dígitos, aceptada con o sin guiones y guardada sin guiones; DEBE ser única entre perfiles (FA-02). Cualquier otro formato se rechaza e informa que debe tener 9 dígitos.
- **FR-008**: La cuenta bancaria DEBE ser un IBAN de Costa Rica ("CR" más 20 dígitos), validado solo por formato y guardado completo. Cualquier pantalla o respuesta DEBE mostrarlo únicamente con sus últimos 4 dígitos.
- **FR-009**: Las categorías elegidas DEBEN existir y estar activas; el perfil guarda una o más. Una categoría inexistente o desactivada se rechaza e informa que no está disponible.
- **FR-010**: La zona de cobertura DEBE ser uno o más cantones del catálogo de provincias y cantones; un cantón inexistente se rechaza e informa que la ubicación no es válida.
- **FR-011**: Las categorías y los cantones repetidos en el envío DEBEN contarse una sola vez.
- **FR-012**: El sistema NO DEBE pedir ni guardar fotografías ni disponibilidad horaria en este caso de uso.
- **FR-013**: Todas las validaciones DEBEN aplicarse al confirmar en el servidor, sin depender de la pantalla. El orden de las comprobaciones es: datos obligatorios, formato de contraseña, teléfono, correo, identificación, IBAN, categorías, cantones, y por último unicidad de correo, teléfono e identificación; gana la primera que falle.
- **FR-014**: Una vez registrado, el sistema DEBE informar que el prestador recibirá solicitudes cuando el Administrador de la Plataforma apruebe su perfil, y la cuenta DEBE poder iniciar sesión (CU-09).
- **FR-015**: El sistema DEBE ofrecer sin sesión las categorías activas (solo nombre) y el catálogo de provincias y cantones para llenar el formulario.
- **FR-016**: El perfil DEBE tener un estado entre "Pendiente de verificación", "Activo" y "Rechazado", y un motivo de rechazo opcional. Este caso de uso solo crea perfiles "Pendiente de verificación" (y el demo "Activo"); cambiar el estado y llenar el motivo es del CU-10.
- **FR-017**: Una solicitud DEBE llegarle a un prestador solo si su perfil está "Activo", la categoría de la solicitud está entre las categorías del perfil y el cantón de la solicitud está entre sus cantones de cobertura (regla de coincidencia, RF-03). La lista de solicitudes disponibles DEBE aplicarla.
- **FR-018**: El detalle, la respuesta y el descarte del CU-03 DEBEN aplicar la misma regla: a un prestador que no la cumple se le informa que la solicitud ya no está disponible y no se registra nada. Si el prestador ya respondió esa solicitud, el detalle sigue mostrando su respuesta (FA-04 del CU-03).
- **FR-019**: El sistema DEBE mostrar al Prestador de Servicio con sesión el estado de su propio perfil (con el motivo del rechazo si existe y la cuenta bancaria con últimos 4 dígitos) y la pantalla de inicio del prestador DEBE mostrar el estado y, mientras el perfil no esté "Activo", NO DEBE ofrecer el acceso a solicitudes disponibles (FA-04 del CU-09).
- **FR-020**: El registro DEBE ser accesible desde el inicio de sesión por un enlace, y abandonar el registro DEBE descartar lo ingresado sin guardar nada (FA-04).
- **FR-021**: Los datos de demostración DEBEN crear, solo con el contexto de demostración, un perfil "Activo" para `jorge.brenes@correo.cr` con la categoría "Reparación de urgencia" y los cantones Paraíso, Oreamuno y Turrialba, buscando la cuenta, la categoría y los cantones por correo o por nombre, nunca por identificador fijo. No DEBEN crear a Mario Solís.
- **FR-022**: Las pruebas y la documentación DEBEN reflejar las decisiones diferidas: fotografías (FA-03 del CU-02), disponibilidad (CU-14) y DIMEX.

### Entidades clave

- **Cuenta de usuario** (CU-09, ampliada por CU-08): correo, contraseña protegida, rol, nombre completo y teléfono. Aquí se crea con el rol Prestador de Servicio.
- **Perfil de prestador** (nueva): pertenece a una cuenta (una por cuenta); tiene identificación única, cuenta bancaria, estado (Pendiente de verificación, Activo, Rechazado) y motivo de rechazo opcional.
- **Categorías del prestador** (nueva): relación entre un perfil y las categorías activas que ofrece (una o más).
- **Cantones de cobertura del prestador** (nueva): relación entre un perfil y los cantones del catálogo donde trabaja (uno o más).
- **Categoría de servicio** (CU-11) y **catálogo de provincias y cantones** (CU-01): se reutilizan sin cambios.
- **Solicitud de servicio** (CU-01): la regla de coincidencia compara su categoría y su cantón con los del perfil; no cambia.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: Una persona completa el registro de prestador en menos de 5 minutos.
- **SC-002**: En el 100 % de los registros válidos existen exactamente una cuenta y un perfil "Pendiente de verificación" con todas las categorías y cantones indicados.
- **SC-003**: En el 100 % de los registros con datos faltantes, con formato inválido, o con cédula, correo o teléfono ya registrados, no queda ninguna cuenta ni perfil y se informa el motivo.
- **SC-004**: Ningún prestador con perfil pendiente, rechazado o sin perfil ve solicitudes disponibles ni puede abrirlas, responderlas o descartarlas.
- **SC-005**: Un prestador activo ve solo solicitudes de sus categorías y de sus cantones; ninguna solicitud de otra categoría o zona le aparece ni puede responderla.
- **SC-006**: Ninguna respuesta ni pantalla muestra la contraseña ni la cuenta bancaria completa.
- **SC-007**: Se cumplen sin excepciones los escenarios del CU-02: flujo principal, FA-01, FA-02 y FA-04; FA-03 queda diferido. Se cumple el FA-04 del CU-09 para el perfil pendiente y el rechazado.
- **SC-008**: Los demos de CU-03 y CU-04 con Jorge siguen funcionando después de aplicar los datos de demostración.

## Supuestos

- Decisiones del grupo para esta rama (acordadas con Joel y el issue #34), no están en los documentos originales:
  1. **Registro público en una transacción**: cuenta (rol Prestador de Servicio) y perfil juntos; `UserAccountEntity` gana un constructor que recibe el rol, sin cambiar los existentes.
  2. **Validaciones iguales a las del CU-08**, con sus mismos códigos 1004, 1005, 1006, 2003 y 2004. `RegisterClientAccountHandlerImpl` no se modifica.
  3. **Identificación**: solo cédula física de 9 dígitos, con o sin guiones, guardada sin guiones, única entre perfiles. DIMEX diferido (brecha 13).
  4. **Cuenta bancaria**: IBAN de Costa Rica ("CR" + 20 dígitos) por formato, guardado completo, mostrado con los últimos 4.
  5. **Categorías y zona**: una o más categorías activas y uno o más cantones del catálogo, en tablas propias.
  6. **Fotografías diferidas**: no se piden ni se guardan; brecha 12; el FA-03 del `.feature` queda diferido.
  7. **Disponibilidad horaria**: fuera del CU-02 (CU-14, brecha 5); no es obligatoria.
  8. **Regla de coincidencia del RF-03** (cierra el #45 y la brecha 6), aplicada en la lista, el detalle, la respuesta y el descarte del CU-03.
  9. **FA-04 del CU-09 mínimo**: estado y motivo en la pantalla de inicio del prestador; la lista de pendientes del Administrador es del CU-10.
  10. **Datos de demostración**: perfil "Activo" de Jorge; el flujo principal se prueba con Mario Solís, sin cuenta.
  11. **Frontend**: ruta pública `/register/service-provider` con enlace desde el inicio de sesión; sin subida de archivos.
  12. **Errores**: códigos nuevos 7001 a 7004 (confirmados).
  13. **Dueño del perfil**: el CU-02 es el dueño de `provider_profiles` (inglés, sin fotografías, estado Pendiente de verificación, Activo o Rechazado, motivo de rechazo opcional) y de `GET /api/private/service-provider/profile`. El CU-10 usa esa tabla para aprobar o rechazar.
  14. **Cuenta bancaria sin restricción de unicidad**: dos prestadores pueden registrar la misma cuenta (por ejemplo, un negocio familiar). No hay error ni escenario por IBAN duplicado.
  15. **Brechas**: las fotografías diferidas son la brecha 12 y la cédula física únicamente (DIMEX diferido) es la brecha 13; se cierra la brecha 6.
- Decisiones tomadas al escribir esta spec (no están en los documentos ni en las decisiones anteriores; ver `plan.md`):
  - Los mensajes y códigos de categoría no disponible (4001) y ubicación no válida (4002) se reutilizan; los códigos nuevos son solo de identificación, IBAN y perfil inexistente.
  - El IBAN se acepta con o sin espacios y en cualquier mayúscula/minúscula, y se guarda sin espacios y en mayúsculas.
  - La lista pública de categorías solo expone el nombre y el identificador, no las tarifas.
  - El prestador que ya respondió una solicitud sigue viéndola aunque ya no cumpla la regla (FA-04 del CU-03 prevalece, igual que prevalece sobre FA-02).
  - Una cuenta tiene un solo rol: un correo de Cliente no se puede reusar para un perfil de prestador.
  - Los datos de ejemplo de Mario (cédula, teléfono, IBAN, cantones) son de ejemplo y se fijan en el `.feature` (ver tareas).
- La Cliente y los prestadores de demostración ya existen (CU-01, CU-04). El prestador de demostración de CU-03 y CU-04 es `jorge.brenes@correo.cr`.
- Hay que actualizar en el mismo PR el CU-02, RF-02, RF-03, el `.feature` del CU-02, el registro de brechas y la nota del #45 con estas decisiones (principio I de la constitución); está en `tasks.md`.
