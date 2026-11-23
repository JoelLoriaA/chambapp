# Especificación de la funcionalidad: CU-10 — Revisar y verificar perfiles de prestador

**Rama**: `feature/CU-10-review-provider-profiles`

**Creada**: 2026-11-22

**Estado**: Borrador

**Issue**: [#20](https://github.com/JoelLoriaA/chambapp-if6100/issues/20)

**Fuentes**: [CU-10](../../docs/03-casos-de-uso/CU-10-verificar-prestador.md) · [RF-11](../../docs/02-requerimientos/funcionales/RF-11-verificar-prestador.md) · [RS-03](../../docs/02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), puntos 2, 5 y 6 · [escenarios](../../docs/04-pruebas/CU-10-verificar-prestador.feature) · modelo del perfil de prestador del [CU-02](../../docs/03-casos-de-uso/CU-02-registrar-perfil-de-prestador.md), rama `origin/feature/CU-02-register-provider` (`specs/012-register-provider/data-model.md`, `spec.md`) · [brechas](../../docs/07-construccion/brechas-de-requerimientos.md) 12 y 14

> Esta especificación reemplaza por completo la spec anterior de la rama `feature/CU-10-verify-provider`, que se descarta. El nombre corto de la carpeta (`verify-provider`) es un identificador; el nombre de la rama es el que pediste.

## Alcance

**Incluye** (flujo principal, FA-01, FA-02, FA-03 y FA-04 del CU-10):

- El Administrador de la Plataforma ve la lista de perfiles de Prestador de Servicio en estado "Pendiente de verificación", del registro más antiguo al más reciente (paso 2).
- El Administrador abre un perfil puntual y ve el nombre completo, el número de identificación, el correo, el teléfono, las categorías y los cantones de cobertura del prestador (paso 4).
- Aprueba el perfil: pasa a "Activo", sale de la lista de pendientes y, a partir de ese momento, el prestador recibe solicitudes con la regla de coincidencia de RF-03 que ya trae el CU-02 (pasos 6 a 8).
- Rechaza el perfil indicando un motivo obligatorio: pasa a "Rechazado", se guarda el motivo y el prestador no recibe solicitudes (FA-01).
- No registra el rechazo si el motivo falta, está vacío o solo tiene espacios (FA-02).
- Informa que no hay perfiles pendientes (FA-03) y conserva el perfil en "Pendiente de verificación" si el Administrador sale sin decidir (FA-04).
- Solo decide sobre perfiles en estado "Pendiente de verificación"; si otro Administrador ya decidió o el perfil no existe, no cambia nada.
- Que el resultado de la verificación llegue al prestador como el **estado de su propio perfil** (cuando consulta su perfil ve "Activo" o "Rechazado" con el motivo, comportamiento ya definido por el CU-02 y el CU-09 FA-04).
- Un enlace desde la pantalla de inicio del Administrador hacia la lista de perfiles pendientes.

**No incluye**:

- **Las fotografías del documento de identidad y de perfil** (RS-03, punto 6): están **diferidas** porque el CU-02 no las pide, no las guarda ni las expone (brecha 12). El Administrador compara los datos de identidad **declarados** (nombre, identificación, correo, teléfono) con lo que tiene a la vista y con las categorías y la zona que el prestador declara; no hay imágenes que comparar.
- **Notificaciones push o por correo**: **diferidas** (brecha 14, mismo criterio que la brecha 8). El prestador se entera del resultado al consultar su perfil.
- La tabla del perfil de prestador y su registro (CU-02): el CU-10 **reutiliza** `provider_profiles` y sus tablas relacionadas tal como las define el CU-02 y no las modifica, salvo las columnas de auditoría de la decisión descritas en [data-model.md](data-model.md).
- Editar un perfil, revertir una decisión (volver un perfil "Activo" o "Rechazado" a "Pendiente de verificación"), reenviar una solicitud de verificación o borrar perfiles.
- Que el prestador corrija su perfil rechazado.
- La disponibilidad horaria del prestador (CU-14, brecha 5).
- Cualquier acción sobre cuentas de Cliente o sobre el estado de la cuenta (bloqueos del CU-09).
- Validar el dígito de control del IBAN ni mostrar la cuenta bancaria con datos completos: el Administrador no necesita la cuenta bancaria para verificar la identidad; el detalle solo muestra el nombre, la identificación, el correo, el teléfono, las categorías y los cantones.

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia de usuario 1 — Ver la lista de perfiles pendientes (Prioridad: P1) 🎯 MVP

El Administrador de la Plataforma abre la opción de verificar prestadores y ve los perfiles en estado "Pendiente de verificación", del más antiguo al más reciente, con los datos que le permiten reconocerlos. Si no hay pendientes, se lo informe.

**Por qué esta prioridad**: es el punto de entrada del caso de uso y sin ella el Administrador no tiene a quién revisar; se puede probar sola.

**Prueba independiente**: con los perfiles de Mario Solís Vega y Daniela Rojas Brenes pendientes, abrir la opción y comprobar el orden y los datos de la lista; con la base sin pendientes, comprobar el aviso.

**Escenarios de aceptación**:

1. **Dado** que Mario Solís Vega registró un perfil el 14 de octubre de 2026 y Daniela Rojas Brenes el 16 de octubre de 2026, ambos "Pendiente de verificación", **cuando** el Administrador abre la opción de verificar prestadores, **entonces** ve primero el perfil de Mario y después el de Daniela.
2. **Dado** que hay perfiles pendientes, **cuando** el Administrador abre la lista, **entonces** por cada perfil ve el nombre completo, el número de identificación, el correo, el teléfono, las categorías y los cantones de cobertura.
3. **Dado** que un perfil ya está "Activo" o "Rechazado", **cuando** el Administrador abre la lista, **entonces** ese perfil no aparece.
4. **Dado** que no existe ningún perfil "Pendiente de verificación", **cuando** el Administrador abre la opción, **entonces** el sistema informa que no hay perfiles pendientes de verificación (FA-03) y la lista queda vacía.
5. **Dado** que dos perfiles se registraron en el mismo instante, **cuando** el Administrador abre la lista, **entonces** el orden entre ellos es estable y no cambia entre dos consultas.

---

### Historia de usuario 2 — Revisar el detalle de un perfil (Prioridad: P1)

El Administrador selecciona un perfil de la lista y ve todos los datos de identidad y de cobertura que el prestador declaró, para decidir si lo aprueba o lo rechaza.

**Por qué esta prioridad**: es el paso 4 del flujo principal; sin el detalle no hay nada que revisar, y el detalle es lo que el Administrador mira antes de decidir.

**Prueba independiente**: abrir el perfil de Mario Solís Vega y comprobar que se muestran sus datos, sus categorías y sus cantones de cobertura.

**Escenarios de aceptación**:

1. **Dado** que el perfil de Mario Solís Vega está "Pendiente de verificación", **cuando** el Administrador lo abre, **entonces** ve el nombre "Mario Solís Vega", la identificación "1-0000-0002", el correo, el teléfono, la categoría "Flete" y los cantones de cobertura, y el estado "Pendiente de verificación".
2. **Dado** que el detalle de un perfil está abierto, **cuando** el Administrador vuelve a la lista, **entonces** el perfil sigue en "Pendiente de verificación" porque no decidió nada (FA-04).
3. **Dado** que el perfil indicado no existe, **cuando** el Administrador intenta abrirlo, **entonces** el sistema informa que el perfil no existe y no cambia nada.
4. **Dado** que un perfil "Activo" o "Rechazado" existe, **cuando** el Administrador abre su detalle, **entonces** ve sus datos junto con el estado y, si fue rechazado, el motivo; no se le ofrece decidir de nuevo.

---

### Historia de usuario 3 — Aprobar un perfil (Prioridad: P1)

El Administrador aprueba el perfil revisado. El perfil pasa a "Activo", desaparece de la lista de pendientes y el prestador queda habilitado para recibir solicitudes de sus categorías y cantones.

**Por qué esta prioridad**: es la postcondición de éxito del caso de uso y el criterio de aceptación de RF-11 que habilita a los prestadores verificados.

**Prueba independiente**: aprobar el perfil de Mario y comprobar que queda "Activo", que sale de la lista de pendientes, que su propio perfil muestra "Activo" y que ahora ve solicitudes de su categoría y zona.

**Escenarios de aceptación**:

1. **Dado** que el perfil de Mario está "Pendiente de verificación", **cuando** el Administrador lo aprueba, **entonces** el perfil queda en estado "Activo" y la lista de pendientes muestra solo el perfil de Daniela.
2. **Dado** que Mario consulta su perfil después de la aprobación, **cuando** abre su estado, **entonces** ve "Activo" (resultado de la verificación, brecha 14).
3. **Dado** que Mario está "Activo" y existe una solicitud pendiente de "Flete" en un cantón de su cobertura, **cuando** consulta sus solicitudes disponibles, **entonces** la ve (regla de coincidencia del CU-02, RF-03).
4. **Dado** que el perfil ya fue aprobado por otro Administrador, **cuando** este Administrador intenta aprobarlo otra vez, **entonces** el sistema informa que solo se puede decidir un perfil pendiente de verificación y el perfil sigue "Activo" sin cambios.
5. **Dado** que el perfil indicado no existe, **cuando** el Administrador lo aprueba, **entonces** el sistema informa que el perfil no existe y no cambia nada.

---

### Historia de usuario 4 — Rechazar un perfil con motivo (Prioridad: P1)

El Administrador rechaza el perfil e indica el motivo. El perfil pasa a "Rechazado", el motivo queda guardado, el prestador lo ve en su propio perfil y no recibe solicitudes.

**Por qué esta prioridad**: es FA-01 y un criterio de aceptación explícito de RF-11: un rechazo sin motivo no le dice al prestador qué corregir.

**Prueba independiente**: rechazar el perfil de Daniela con un motivo y comprobar el estado, el motivo guardado, lo que ve Daniela en su perfil y que no ve solicitudes disponibles.

**Escenarios de aceptación**:

1. **Dado** que el perfil de Daniela está "Pendiente de verificación", **cuando** el Administrador lo rechaza indicando el motivo "La fotografía del documento de identidad no es legible", **entonces** el perfil queda "Rechazado" con ese motivo y Daniela no aparece en la lista de pendientes.
2. **Dado** que Daniela consulta su perfil después del rechazo, **cuando** abre su estado, **entonces** ve "Rechazado" con el motivo indicado (resultado de la verificación, brecha 14).
3. **Dado** que Daniela está "Rechazada", **cuando** consulta sus solicitudes disponibles, **entonces** no ve ninguna (RF-03).
4. **Dado** que el perfil ya está "Rechazado" o "Activo", **cuando** el Administrador intenta rechazarlo, **entonces** el sistema informa que solo se puede decidir un perfil pendiente de verificación y no cambia el estado ni el motivo.
5. **Dado** que el perfil indicado no existe, **cuando** el Administrador lo rechaza, **entonces** el sistema informa que el perfil no existe y no cambia nada.

---

### Historia de usuario 5 — No registrar un rechazo sin motivo (Prioridad: P2)

Si el Administrador confirma el rechazo sin escribir el motivo, o escribiendo solo espacios, el sistema no registra nada e informa que el motivo es obligatorio, para que lo escriba y confirme de nuevo (FA-02).

**Por qué esta prioridad**: protege la regla de RF-11 de que el rechazo lleve motivo, pero depende de que el rechazo ya exista.

**Prueba independiente**: intentar rechazar el perfil de Daniela con el motivo vacío, nulo y de solo espacios, y comprobar el aviso y que el perfil sigue pendiente.

**Escenarios de aceptación**:

1. **Dado** que el perfil de Daniela está "Pendiente de verificación", **cuando** el Administrador confirma el rechazo sin indicar motivo, **entonces** el sistema no registra el rechazo, informa que el motivo es obligatorio y el perfil sigue "Pendiente de verificación".
2. **Dado** el mismo perfil, **cuando** el Administrador indica un motivo formado solo por espacios, **entonces** el sistema tampoco registra el rechazo e informa que el motivo es obligatorio.
3. **Dado** que se informó que falta el motivo, **cuando** el Administrador lo escribe y confirma, **entonces** el perfil queda "Rechazado" con ese motivo.

---

### Casos límite

- Perfil en estado "Activo" o "Rechazado": no se puede volver a decidir; se informa y nada cambia (RF-11: "solo permite aprobar o rechazar perfiles en estado Pendiente de verificación").
- Dos Administradores deciden el mismo perfil al mismo tiempo: solo una decisión se registra; la segunda recibe el aviso de que el perfil ya no está pendiente y el estado final es el de la primera decisión.
- El motivo del rechazo se guarda sin los espacios al inicio y al final; uno de exactamente 500 caracteres es válido y uno de 501 no, e se informa el límite.
- Un motivo con acentos, signos de puntuación y saltos de línea es válido.
- Perfiles pendientes registrados en el mismo instante: el orden es estable (desempate por identificador) y dos consultas seguidas devuelven el mismo orden.
- El número de identificación se muestra con el formato costarricense "9-9999-9999" aunque se guarde sin guiones.
- Un perfil rechazado conserva el motivo; uno aprobado nunca tiene motivo.
- La lista y el detalle no muestran la cuenta bancaria (IBAN) ni la contraseña, y el detalle tampoco muestra las fotografías porque no existen (brecha 12).
- Un usuario sin sesión intenta ver la lista, ver un detalle, aprobar o rechazar: se le niega el acceso y nada cambia. Un Cliente o un Prestador con sesión: también se le niega el acceso (RS-03, punto 2).
- Que el prestador consulte su perfil después de la decisión no depende de que tenga una notificación: si nunca la consulta, el estado queda igual en el sistema.

## Requisitos *(obligatorio)*

### Requisitos funcionales

- **FR-001**: El sistema DEBE listar al Administrador de la Plataforma los perfiles de Prestador de Servicio en estado "Pendiente de verificación", del registro más antiguo al más reciente, con un desempate estable cuando dos perfiles tienen la misma fecha de registro.
- **FR-002**: El sistema NO DEBE incluir en esa lista los perfiles "Activos" ni los "Rechazados".
- **FR-003**: Por cada perfil, el sistema DEBE mostrar al Administrador el nombre completo, el número de identificación, el correo, el teléfono, las categorías de servicio y los cantones de cobertura del prestador.
- **FR-004**: El sistema DEBE informar al Administrador cuando no hay perfiles pendientes de verificación (FA-03).
- **FR-005**: El sistema DEBE mostrar el detalle de un perfil con los mismos datos de FR-003 y su estado, y, cuando el perfil esté "Rechazado", su motivo.
- **FR-006**: El sistema DEBE permitir al Administrador aprobar un perfil en estado "Pendiente de verificación"; al aprobarlo, el perfil pasa a "Activo" y deja de aparecer en la lista de pendientes.
- **FR-007**: El sistema DEBE permitir al Administrador rechazar un perfil en estado "Pendiente de verificación" indicando un motivo; al rechazarlo, el perfil pasa a "Rechazado" y guarda el motivo.
- **FR-008**: El rechazo DEBE obligar a un motivo con texto, guardado sin espacios al inicio ni al final, de máximo 500 caracteres. Un motivo nulo, vacío o de solo espacios NO DEBE registrar el rechazo, e DEBE informarse que el motivo es obligatorio (FA-02).
- **FR-009**: El sistema NO DEBE aprobar ni rechazar un perfil que no esté en estado "Pendiente de verificación", e DEBE informar que solo se puede decidir un perfil pendiente de verificación, sin cambiar el estado ni el motivo existente.
- **FR-010**: El sistema NO DEBE aprobar ni rechazar un perfil que no existe, e DEBE informarlo sin cambiar nada.
- **FR-011**: Todas las reglas de FR-006 a FR-010 DEBEN aplicarse al confirmar la decisión y validarse de nuevo justo antes de guardarla, de modo que dos decisiones simultáneas sobre el mismo perfil no se registren las dos.
- **FR-012**: Tras la aprobación, el perfil DEBE quedar "Activo" y, desde ese momento, el prestador DEBE recibir las solicitudes de sus categorías y cantones según la regla de coincidencia de RF-03 del CU-02.
- **FR-013**: Tras el rechazo, el perfil DEBE quedar "Rechazado" y el prestador NO DEBE recibir solicitudes.
- **FR-014**: El sistema DEBE registrar, por cada decisión, la fecha y hora en que se tomó y la cuenta del Administrador que la tomó, y NO DEBE alterar las decisiones anteriores.
- **FR-015**: El Prestador de Servicio DEBE ver el resultado de la verificación como el estado de su propio perfil ("Activo" o "Rechazado" con el motivo), comportamiento que ya ofrece el CU-02; el CU-10 no envía notificaciones push ni por correo (brecha 14).
- **FR-016**: Si el Administrador abre un perfil y sale sin aprobarlo ni rechazarlo, el perfil DEBE conservar el estado "Pendiente de verificación" y seguir en la lista (FA-04).
- **FR-017**: Solo el Administrador de la Plataforma DEBE poder ver la lista, ver un detalle, aprobar y rechazar perfiles (RS-03, punto 2). Cualquier otra persona, o quien no tenga sesión, queda sin acceso y nada cambia.
- **FR-018**: El sistema NO DEBE exponer en la lista ni en el detalle la cuenta bancaria del prestador ni la contraseña de su cuenta, y DEBE mostrar el número de identificación en el formato costarricense legible aunque se guarde sin guiones.
- **FR-019**: Tras una decisión, la lista de pendientes DEBE reflejarla sin que el Administrador recargue la página.
- **FR-020**: El sistema DEBE ofrecer al Administrador un acceso desde su pantalla de inicio hacia la lista de perfiles pendientes de verificación.

### Entidades clave

- **Perfil de Prestador de Servicio**: perfil que el prestador registra en el CU-02. Tiene una cuenta asociada (con nombre completo, correo y teléfono), un número de identificación, una cuenta bancaria, un estado ("Pendiente de verificación", "Activo" o "Rechazado"), un motivo de rechazo opcional, sus categorías de servicio y sus cantones de cobertura, y fechas de creación y de última modificación. Esta funcionalidad solo lee sus datos y cambia su estado, su motivo y la auditoría de la decisión.
- **Decisión de verificación**: resultado de aprobar o rechazar un perfil. Tiene la fecha y hora de la decisión y el Administrador de la Plataforma que la tomó; el motivo acompaña a la decisión cuando es un rechazo.
- **Administrador de la Plataforma**: persona con sesión iniciada y rol de administración; única que puede revisar, aprobar y rechazar perfiles.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: Un Administrador decide sobre un perfil pendiente en menos de 1 minuto desde que abre el detalle.
- **SC-002**: En el 100 % de los intentos de decidir un perfil que no está pendiente, o que no existe, se informa el motivo y el perfil conserva su estado y su motivo.
- **SC-003**: El 100 % de los rechazos sin motivo (nulo, vacío o solo espacios) no se registra y el perfil sigue pendiente.
- **SC-004**: En las pruebas de acceso, ninguna persona sin rol de Administrador de la Plataforma logra ver la lista, ver un detalle, aprobar ni rechazar, y ningún perfil cambia de estado por esos intentos.
- **SC-005**: Los escenarios del CU-10 dentro de este alcance (flujo principal, FA-01, FA-02, FA-03, FA-04 y el de un Cliente que intenta verificar) se cumplen sin excepciones, con la cobertura provisional documentada para la comparación visual del documento de identidad (brecha 12).
- **SC-006**: Tras una decisión, el perfil desaparece de la lista de pendientes y el prestador ve el nuevo estado en su propio perfil, sin recargar la página.

## Supuestos

- El CU-02 está integrado: la tabla `provider_profiles`, sus tablas de categorías y cantones, la entidad, el repositorio y los estados (`PENDING_VERIFICATION`, `ACTIVE`, `REJECTED`) existen tal como los define `specs/012-register-provider/data-model.md`. El CU-10 no crea esas tablas.
- El nombre completo, el correo y el teléfono están en `user_accounts` (`full_name`, `email`, `phone`), que el CU-08 agregó; el CU-10 solo los lee.
- El perfil no guarda fotografías; la comparación con el documento de identidad se hace con los datos declarados (brecha 12, cobertura provisional en el CU-10 y en su `.feature`).
- No existen notificaciones push ni por correo; el resultado llega al prestador a través del estado de su perfil, que ya consulta al entrar (CU-09 FA-04) (brecha 14, decisión "Diferida", mismo criterio que la brecha 8).
- El Administrador ya inició sesión (CU-09) y su cuenta existe desde la puesta en marcha (decisión #47).
- Un perfil "Pendiente de verificación" nunca tiene motivo de rechazo; el motivo se escribe por primera vez en el rechazo y no se borra en otra decisión porque no se puede volver a decidir el mismo perfil.
- No se puede deshacer una decisión dentro de este alcance: un perfil rechazado no se puede volver a someter a verificación ni corregir desde el sistema.
- Los perfiles pendientes son pocos (el registro es manual y público), así que la lista no necesita paginación en este alcance; si crece, se agrega como una brecha.
- La confirmación del rechazo en la pantalla pide el motivo y lo valida antes de llamar al sistema, pero la regla se aplica igual al confirmar, sin depender de la pantalla (FR-008).
