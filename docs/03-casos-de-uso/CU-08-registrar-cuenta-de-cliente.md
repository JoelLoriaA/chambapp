# Caso de Uso

## Título del Caso de Uso
CU-08 — Registrar cuenta de cliente

## Descripción
Permite que una persona cree su cuenta de Cliente indicando su nombre completo, su número de teléfono, su correo electrónico y una contraseña. Con la cuenta creada, el Cliente puede iniciar sesión (CU-09) y publicar solicitudes de servicio a su nombre (CU-01).

Atiende el requerimiento funcional [RF-09](../02-requerimientos/funcionales/RF-09-registrar-cuenta-de-cliente.md) (Registrar cuenta de cliente, Problema 1).

## Actores
- **Primarios**: Cliente
- **Secundarios**: Ninguno

## Precondiciones
- La persona no tiene una sesión iniciada en la aplicación.

## Postcondiciones
**Éxito (flujo principal):**
- La cuenta de Cliente queda registrada con el nombre completo, el teléfono, el correo electrónico y la contraseña indicados.
- La cuenta queda habilitada para iniciar sesión (CU-09).
- La contraseña queda almacenada de forma que nadie puede leerla, incluido el Administrador de la Plataforma.

**Falla o cancelación (FA-01 a FA-04):**
- No se registra ninguna cuenta y los datos ingresados se descartan, salvo que el Cliente los corrija y vuelva a confirmar.

## Flujo Principal
1. El **Cliente** selecciona la opción de crear una cuenta.
2. El sistema solicita el nombre completo, el teléfono, el correo electrónico y la contraseña.
3. El **Cliente** indica su nombre completo, su teléfono y su correo electrónico.
4. El **Cliente** define su contraseña.
5. El **Cliente** confirma el registro.
6. El sistema valida que los cuatro datos estén completos, que la contraseña cumpla el formato requerido y que el correo electrónico y el teléfono no pertenezcan a otra cuenta.
7. El sistema registra la cuenta y confirma su creación al **Cliente**.

## Flujos Alternativos
### FA-01: Falta un dato obligatorio
1. El sistema detecta en el paso 6 del flujo principal que falta el nombre completo, el teléfono, el correo electrónico o la contraseña.
2. El sistema no registra la cuenta, resalta en rojo el input faltante con un borde de error (`#FF3B30`), despliega un texto de ayuda sutil indicando que el campo es obligatorio y frena el registro.
3. El **Cliente** completa el dato faltante.
4. El caso de uso continúa en el paso 5 del flujo principal.

### FA-02: La contraseña no cumple el formato requerido
1. El sistema detecta en el paso 6 del flujo principal que la contraseña tiene menos de 8 caracteres o no incluye al menos una letra y un número.
2. El sistema no registra la cuenta, marca el campo de contraseña con un borde rojo y despliega un checklist dinámico que indica visualmente los requisitos incumplidos.
3. El **Cliente** define una nueva contraseña cumpliendo los parámetros.
4. El caso de uso continúa en el paso 5 del flujo principal.

### FA-03: El correo electrónico o el teléfono ya pertenecen a otra cuenta
1. El sistema detecta en el paso 6 del flujo principal que el correo electrónico o el teléfono ya están asociados a otra cuenta.
2. El sistema no registra la cuenta, muestra una tarjeta de alerta visual destacada indicando cuál de los dos datos ya está en uso, y presenta de forma contextual el enlace directo para que el **Cliente** pueda ir a iniciar sesión (CU-09) sin perder el flujo.
3. El **Cliente** indica un correo electrónico o un teléfono distinto (o decide iniciar sesión).
4. El caso de uso continúa en el paso 5 del flujo principal (o termina si decide iniciar sesión).

### FA-04: El Cliente cancela el registro
1. El **Cliente** cancela el registro antes de confirmarlo (en cualquier punto entre los pasos 2 y 4 del flujo principal).
2. El sistema descarta los datos ingresados y no registra ninguna cuenta.
3. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-08.png)

## Requerimientos Especiales
- El sistema no crea la cuenta si falta alguno de los cuatro datos, ni si el correo electrónico o el teléfono ya pertenecen a otra cuenta (criterios de aceptación de RF-09).
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), punto 3: la contraseña tiene al menos 8 caracteres e incluye al menos una letra y un número.
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), punto 5: el sistema no muestra ni entrega la contraseña en texto legible a ninguna persona.

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-08-registrar-cuenta-de-cliente.feature`](../04-pruebas/CU-08-registrar-cuenta-de-cliente.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Andrea Chaves Rojas indica el teléfono 8000-0002, el correo andrea.chaves@correo.cr y la contraseña "Chamba2026", y confirma el registro. | La cuenta queda registrada con los cuatro datos y Andrea ve la confirmación de su creación. |
| **FA-01:** Andrea indica nombre, correo y contraseña, pero confirma sin indicar el teléfono. | El sistema resalta el campo de teléfono en rojo, muestra el mensaje de campo obligatorio y frena el registro sin crear la cuenta. |
| **FA-02:** Andrea completa todos los datos con la contraseña "chamba". | El sistema marca el campo de contraseña en rojo, despliega el checklist del formato requerido y no registra la cuenta. |
| **FA-03:** Andrea intenta registrarse con el correo andrea.chaves@correo.cr, que ya pertenece a una cuenta. | El sistema muestra el banner de alerta de duplicidad con el enlace interactivo directo para iniciar sesión (CU-09) y no registra la cuenta. |
| **FA-04:** Andrea completa nombre y correo y cancela antes de confirmar. | No se registra ninguna cuenta y los datos se descartan. |

---

**Documento Preparado Por:** Jorge Paolo Arellano Maroto  
**Fecha:** 2026-10-19