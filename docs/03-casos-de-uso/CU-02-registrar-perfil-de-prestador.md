# Caso de Uso

## Título del Caso de Uso
CU-02 — Registrar perfil de prestador

## Descripción
Permite a una persona registrar un perfil de Prestador de Servicio con sus datos de identidad (nombre completo y número de cédula), sus datos de contacto y acceso, la cuenta bancaria (IBAN de Costa Rica) en la que recibirá sus liquidaciones, las categorías que ofrece y su zona de cobertura, formada por uno o más cantones del catálogo. La cuenta de acceso se crea junto con el perfil, en una sola operación. Las fotografías (brecha 12), la disponibilidad horaria ([CU-14](CU-14-editar-disponibilidad.md), brecha 5) y el documento DIMEX (brecha 13) quedan fuera de este registro. El perfil queda en estado "Pendiente de verificación" hasta que el Administrador de la Plataforma lo aprueba ([CU-10](CU-10-verificar-prestador.md)); solo entonces empieza a recibir solicitudes.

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
- La cuenta del Prestador de Servicio y su perfil quedan registrados juntos, con el perfil en estado "Pendiente de verificación", con los datos de identidad, el teléfono, el correo electrónico, la cuenta bancaria, al menos una categoría y al menos un cantón de cobertura. No se guardan fotografías (diferidas, brecha 12) ni disponibilidad horaria (CU-14, brecha 5).
- El perfil aparece entre los pendientes de verificación del Administrador de la Plataforma ([CU-10](CU-10-verificar-prestador.md)).
- El Prestador de Servicio no recibe solicitudes hasta que el Administrador de la Plataforma apruebe su perfil ([CU-03](CU-03-responder-a-solicitud-disponible.md)).

**Sin registro (FA-01, FA-02 y FA-04; FA-03 diferido):**
- No se registra ningún perfil ni ninguna cuenta.

## Flujo Principal
1. La persona selecciona la opción de registrar un perfil de **Prestador de Servicio**.
2. El sistema muestra las categorías de servicio activas y los cantones del catálogo de provincias y cantones.
3. El **Prestador de Servicio** indica su nombre completo, su número de cédula física (9 dígitos, con o sin guiones), su teléfono, su correo electrónico y una contraseña.
4. *(Diferido, brecha 12: la fotografía del documento de identidad y la fotografía de perfil no se piden en esta construcción.)*
5. El **Prestador de Servicio** indica la cuenta bancaria IBAN de Costa Rica (`CR` seguido de 20 dígitos) en la que recibirá sus liquidaciones ([CU-17](CU-17-liquidar-ganancias-al-prestador.md)).
6. El **Prestador de Servicio** elige una o más categorías que ofrece.
7. El **Prestador de Servicio** elige uno o más cantones como su zona de cobertura. La disponibilidad horaria no se pide aquí: se indica con [CU-14](CU-14-editar-disponibilidad.md) (brecha 5).
8. El **Prestador de Servicio** confirma el registro.
9. El sistema valida que los datos obligatorios estén completos y tengan el formato correcto, que las categorías estén activas y que el correo electrónico, el teléfono y el número de cédula no pertenezcan a otra cuenta o perfil.
10. El sistema crea la cuenta y registra el perfil en estado "Pendiente de verificación", en una sola operación, e informa al **Prestador de Servicio** que recibirá solicitudes cuando el Administrador de la Plataforma apruebe su perfil. Del IBAN solo se muestran los últimos 4 dígitos.

## Flujos Alternativos
### FA-01: Falta un dato obligatorio
1. El sistema detecta en el paso 9 del flujo principal que falta el nombre completo, el número de identificación, el teléfono, el correo electrónico, la contraseña, la cuenta bancaria, la categoría o el cantón de cobertura (se informa el primero que falta, en ese orden).
2. El sistema no registra el perfil e informa cuál de los datos falta.
3. El **Prestador de Servicio** completa el dato faltante.
4. El caso de uso continúa en el paso 8 del flujo principal.

### FA-02: La identificación, el correo o el teléfono ya están registrados
1. El sistema detecta en el paso 9 del flujo principal que el número de identificación, el correo electrónico o el teléfono ya pertenecen a otra cuenta o perfil.
2. El sistema no registra el perfil ni la cuenta e informa cuál de los datos ya está registrado, sin decir a quién pertenece.
3. El **Prestador de Servicio** corrige el dato, y el caso de uso continúa en el paso 8 del flujo principal; o abandona el registro, y el caso de uso termina.

### FA-03: Fotografía faltante o ilegible — **diferido (brecha 12)**
*Este flujo no se construye en el núcleo: el registro no pide fotografías. Se conserva como referencia hasta que se agregue la carga de fotografías.*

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
- El sistema no registra el perfil si falta el nombre completo, el número de identificación, el teléfono, el correo electrónico, la contraseña, la cuenta bancaria, la categoría o la zona de cobertura (criterio de aceptación de [RF-02](../02-requerimientos/funcionales/RF-02-registrar-perfil-de-prestador.md)). Las fotografías quedan diferidas (brecha 12).
- El sistema no registra el perfil si el correo electrónico, el teléfono o el número de identificación ya pertenecen a otra cuenta o perfil (criterio de aceptación de [RF-02](../02-requerimientos/funcionales/RF-02-registrar-perfil-de-prestador.md)).
- La identificación es una cédula física de 9 dígitos, que se acepta con o sin guiones y se guarda sin ellos; el documento DIMEX queda diferido (brecha 13). La cuenta bancaria es un IBAN de Costa Rica (`CR` y 20 dígitos), del que solo se valida el formato y solo se muestran los últimos 4 dígitos.
- El teléfono (8 dígitos), el correo electrónico y la contraseña siguen las mismas validaciones del registro del Cliente ([CU-08](CU-08-registrar-cuenta-de-cliente.md)).
- La zona de cobertura son uno o más cantones del catálogo de provincias y cantones ([CU-01](CU-01-publicar-solicitud-de-servicio.md), brecha 1).
- El perfil registrado queda en estado "Pendiente de verificación" (criterio de aceptación de [RF-02](../02-requerimientos/funcionales/RF-02-registrar-perfil-de-prestador.md)) hasta que el Administrador de la Plataforma lo aprueba ([RF-11](../02-requerimientos/funcionales/RF-11-verificar-prestador.md), [CU-10](CU-10-verificar-prestador.md)).
- Las categorías que se ofrecen son las activas que mantiene el Administrador de la Plataforma ([RF-12](../02-requerimientos/funcionales/RF-12-mantener-categorias-de-servicio.md)).
- La disponibilidad horaria se indica y edita con [CU-14](CU-14-editar-disponibilidad.md), no en este registro (brecha 5).
- Mientras el perfil esté "Pendiente de verificación" o "Rechazado", el Prestador de Servicio ve el estado de su perfil al entrar (con el motivo si fue rechazado) y no recibe solicitudes; solo un perfil "Activo" cuya categoría y cantón coinciden con los de la solicitud las recibe ([RF-03](../02-requerimientos/funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md)).
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), punto 3: la contraseña tiene al menos 8 caracteres e incluye al menos una letra y un número.
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), implicaciones: la fotografía del documento de identidad solo la ve el Administrador de la Plataforma (aplica cuando se construyan las fotografías, brecha 12).

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-02-registrar-perfil-de-prestador.feature`](../04-pruebas/CU-02-registrar-perfil-de-prestador.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Mario Solís Vega, sin cuenta, indica su nombre, la cédula 1-0000-0003, el teléfono 8000-0004, el correo mario.solis@correo.cr, la contraseña "Fletes2026" y la cuenta IBAN terminada en 4471, elige "Flete" y los cantones Cartago y Paraíso, y confirma. | Se crea la cuenta de Mario y su perfil queda "Pendiente de verificación"; se muestra la cuenta terminada en 4471 y Mario no recibe solicitudes todavía. |
| **FA-01:** Mario completa todo menos la cuenta bancaria y confirma. | No se registra el perfil y se informa que falta la cuenta bancaria. |
| **FA-02:** Pablo Jiménez Arce se registra con la cédula 1-0000-0001, que ya pertenece al perfil de Jorge Brenes Campos. | No se registra el perfil y se informa que el número de identificación ya está registrado. |
| **FA-03 (diferido, brecha 12):** Mario confirma sin adjuntar la fotografía de perfil. | No se construye en el núcleo: el registro no pide fotografías. |
| **FA-04:** Mario llena parte del registro y cancela antes de confirmar. | No se registra ninguna cuenta ni perfil. |

---

**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-10-25
