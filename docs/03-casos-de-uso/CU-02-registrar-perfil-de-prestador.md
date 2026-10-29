# Caso de Uso

## Título del Caso de Uso
CU-02 — Registrar perfil de prestador

## Descripción
Permite a una persona registrar un perfil de Prestador de Servicio con sus datos de identidad (nombre completo, número de identificación, fotografía del documento de identidad y fotografía de perfil), sus datos de contacto y acceso, la cuenta bancaria en la que recibirá sus liquidaciones, las categorías que ofrece, su zona de cobertura y su disponibilidad horaria. El perfil queda en estado "Pendiente de verificación" hasta que el Administrador de la Plataforma lo aprueba ([CU-10](CU-10-verificar-prestador.md)); solo entonces empieza a recibir solicitudes.

Atiende el requerimiento funcional [RF-02](../02-requerimientos/funcionales/RF-02-registrar-perfil-de-prestador.md) (Registrar perfil de prestador, Problema 1).

Issue de construcción: [#12](https://github.com/JoelLoriaA/chambapp-if6100/issues/12).

## Actores
- **Primarios**: Prestador de Servicio
- **Secundarios**: Ninguno

## Precondiciones
- La persona no tiene una cuenta registrada.
- Existe al menos una categoría de servicio activa ([CU-11](CU-11-mantener-categorias-de-servicio.md)).

## Postcondiciones
**Éxito (flujo principal):**
- El perfil queda registrado en estado "Pendiente de verificación" con los datos de identidad, el teléfono, el correo electrónico, la cuenta bancaria, al menos una categoría, la zona de cobertura y la disponibilidad horaria.
- El perfil aparece entre los pendientes de verificación del Administrador de la Plataforma ([CU-10](CU-10-verificar-prestador.md)).
- El Prestador de Servicio no recibe solicitudes hasta que el Administrador de la Plataforma apruebe su perfil ([CU-03](CU-03-responder-a-solicitud-disponible.md)).

**Sin registro (FA-01, FA-02, FA-03 y FA-04):**
- No se registra ningún perfil.

## Flujo Principal
1. La persona selecciona la opción de registrar un perfil de **Prestador de Servicio**.
2. El sistema muestra las categorías de servicio activas.
3. El **Prestador de Servicio** indica su nombre completo, su número de identificación, su teléfono, su correo electrónico y una contraseña.
4. El **Prestador de Servicio** adjunta una fotografía de su documento de identidad y una fotografía de perfil.
5. El **Prestador de Servicio** indica la cuenta bancaria en la que recibirá sus liquidaciones ([CU-17](CU-17-liquidar-ganancias-al-prestador.md)).
6. El **Prestador de Servicio** elige una o más categorías que ofrece.
7. El **Prestador de Servicio** indica su zona de cobertura geográfica y su disponibilidad horaria.
8. El **Prestador de Servicio** confirma el registro.
9. El sistema valida que los datos obligatorios estén completos, que las dos fotografías se puedan leer y que el número de identificación y el correo electrónico no pertenezcan a otro perfil.
10. El sistema registra el perfil en estado "Pendiente de verificación" e informa al **Prestador de Servicio** que recibirá solicitudes cuando el Administrador de la Plataforma apruebe su perfil.

## Flujos Alternativos
### FA-01: Falta un dato obligatorio
1. El sistema detecta en el paso 9 del flujo principal que falta el nombre completo, el número de identificación, el teléfono, el correo electrónico, la contraseña, la cuenta bancaria, la categoría o la zona de cobertura.
2. El sistema no registra el perfil e informa cuál de los datos falta.
3. El **Prestador de Servicio** completa el dato faltante.
4. El caso de uso continúa en el paso 8 del flujo principal.

### FA-02: La identificación o el correo ya están registrados
1. El sistema detecta en el paso 9 del flujo principal que el número de identificación o el correo electrónico ya pertenecen a otro perfil.
2. El sistema no registra el perfil e informa cuál de los dos datos ya está registrado.
3. El **Prestador de Servicio** corrige el dato, y el caso de uso continúa en el paso 8 del flujo principal; o abandona el registro, y el caso de uso termina.

### FA-03: Fotografía faltante o ilegible
1. El sistema detecta en el paso 9 del flujo principal que falta la fotografía del documento de identidad o la fotografía de perfil, o que alguna de ellas no se puede leer.
2. El sistema no registra el perfil e informa cuál de las fotografías debe adjuntar de nuevo.
3. El **Prestador de Servicio** adjunta la fotografía.
4. El caso de uso continúa en el paso 8 del flujo principal.

### FA-04: Abandono del registro
1. El **Prestador de Servicio** cancela el registro antes de confirmarlo (en cualquier punto entre los pasos 2 y 8 del flujo principal).
2. El sistema descarta los datos indicados y no registra ningún perfil.
3. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-02.png)

## Requerimientos Especiales
- El sistema no registra el perfil si falta el nombre completo, el número de identificación, el teléfono, el correo electrónico, la contraseña, la fotografía del documento de identidad, la fotografía de perfil, la cuenta bancaria, la categoría o la zona de cobertura (criterio de aceptación de [RF-02](../02-requerimientos/funcionales/RF-02-registrar-perfil-de-prestador.md)).
- El sistema no registra el perfil si el correo electrónico o el número de identificación ya pertenecen a otro perfil (criterio de aceptación de [RF-02](../02-requerimientos/funcionales/RF-02-registrar-perfil-de-prestador.md)).
- El perfil registrado queda en estado "Pendiente de verificación" (criterio de aceptación de [RF-02](../02-requerimientos/funcionales/RF-02-registrar-perfil-de-prestador.md)) hasta que el Administrador de la Plataforma lo aprueba ([RF-11](../02-requerimientos/funcionales/RF-11-verificar-prestador.md), [CU-10](CU-10-verificar-prestador.md)).
- Las categorías que se ofrecen son las activas que mantiene el Administrador de la Plataforma ([RF-12](../02-requerimientos/funcionales/RF-12-mantener-categorias-de-servicio.md)).
- La edición posterior de la disponibilidad horaria se describe en [CU-14](CU-14-editar-disponibilidad.md).
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), punto 3: la contraseña tiene al menos 8 caracteres e incluye al menos una letra y un número.
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), implicaciones: la fotografía del documento de identidad solo la ve el Administrador de la Plataforma.

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-02-registrar-perfil-de-prestador.feature`](../04-pruebas/CU-02-registrar-perfil-de-prestador.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Jorge Brenes Campos, sin cuenta, indica su nombre, la identificación 1-0000-0001, el teléfono 8000-0001, el correo jorge.brenes@correo.cr y una contraseña, adjunta las dos fotografías, indica la cuenta bancaria terminada en 0912, elige "Reparación de urgencia", la zona "Cartago, Paraíso y Oreamuno" y la disponibilidad "lunes a sábado, de 7:00 a. m. a 6:00 p. m." y confirma. | El perfil queda "Pendiente de verificación", aparece entre los pendientes del Administrador de la Plataforma y Jorge no recibe solicitudes todavía. |
| **FA-01:** Jorge completa todo menos la cuenta bancaria y confirma. | No se registra el perfil y se informa que falta la cuenta bancaria. |
| **FA-02:** Pablo Jiménez Arce se registra con la identificación 1-0000-0001, que ya pertenece al perfil de Jorge. | No se registra el perfil y se informa que el número de identificación ya está registrado. |
| **FA-03:** Jorge confirma sin adjuntar la fotografía de perfil. | No se registra el perfil y se informa que debe adjuntar la fotografía de perfil. |
| **FA-04:** Jorge llena parte del registro y cancela antes de confirmar. | No se registra ningún perfil. |

---

**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-10-25
