# Plantilla de Caso de Uso

## Título del Caso de Uso
CU-02 — Registrar perfil de prestador

## Descripción
Permite al Prestador de Servicio registrar su perfil indicando la(s) categoría(s) que ofrece, su zona de cobertura geográfica y su disponibilidad horaria, para quedar visible en el catálogo de prestadores de ChambApp y poder recibir solicitudes de clientes. Incluye la edición posterior de su disponibilidad.

Atiende el requerimiento funcional RF-02 (Registrar perfil de prestador, Problema 1).

## Actores
- **Primarios**: Prestador de Servicio
- **Secundarios**: Ninguno

## Precondiciones
- El Prestador de Servicio tiene la aplicación instalada y en funcionamiento.
- El Prestador de Servicio no cuenta con un perfil de prestador activo (aplica al flujo principal; FA-02 parte de un perfil ya activo).

## Postcondiciones
**Éxito (flujo principal):**
- El perfil del Prestador de Servicio queda activo con al menos una categoría, una zona de cobertura y una disponibilidad horaria registradas.
- El Prestador de Servicio queda habilitado para recibir notificaciones de solicitudes que coincidan con su categoría y zona de cobertura (CU-03).

**Éxito (FA-02):**
- La disponibilidad del perfil queda actualizada y el perfil sigue activo con la misma categoría y zona de cobertura.

**Falla o cancelación (FA-03):**
- No se crea ni se activa ningún perfil y los datos ingresados se descartan.

## Flujo Principal
1. El Prestador de Servicio selecciona la opción de registrar su perfil de prestador.
2. El sistema presenta el formulario de registro de perfil.
3. El Prestador de Servicio selecciona una o más categorías que ofrece: limpieza de tanque séptico, flete o reparación de urgencia.
4. El Prestador de Servicio indica su zona de cobertura geográfica.
5. El Prestador de Servicio indica su disponibilidad horaria.
6. El Prestador de Servicio confirma el registro.
7. El sistema activa el perfil y muestra al Prestador de Servicio un mensaje de confirmación con la categoría, la zona de cobertura y la disponibilidad registradas.

## Flujos Alternativos
### FA-01: Falta la categoría o la zona de cobertura
1. El Prestador de Servicio confirma el registro sin haber seleccionado una categoría o sin haber indicado su zona de cobertura (paso 6 del flujo principal).
2. El sistema no activa el perfil e informa cuál de los datos obligatorios falta.
3. El Prestador de Servicio completa el dato faltante.
4. El caso de uso continúa en el paso 6 del flujo principal.

### FA-02: Edición de la disponibilidad de un perfil activo
1. El Prestador de Servicio abre su perfil activo.
2. El Prestador de Servicio selecciona la opción de editar su disponibilidad.
3. El Prestador de Servicio indica la nueva disponibilidad horaria.
4. El Prestador de Servicio confirma el cambio.
5. El sistema muestra la disponibilidad actualizada y mantiene el perfil activo con la misma categoría y zona de cobertura.

### FA-03: Abandono del registro
1. El Prestador de Servicio cancela el registro antes de confirmarlo (en cualquier punto entre los pasos 2 y 5 del flujo principal).
2. El sistema descarta los datos ingresados y no crea ningún perfil.
3. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-02.png)


## Requerimientos Especiales
- El sistema no activa el perfil si falta la categoría o la zona de cobertura (criterio de aceptación de RF-02).
- El Prestador de Servicio puede editar su disponibilidad en cualquier momento después del registro inicial (criterio de aceptación de RF-02).

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-02-registrar-perfil-de-prestador.feature`](../04-pruebas/CU-02-registrar-perfil-de-prestador.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Jorge Brenes Campos, sin perfil, selecciona la categoría "Reparación de urgencia", la zona "Cartago, Paraíso y Oreamuno" y la disponibilidad "lunes a sábado, de 6:00 a. m. a 8:00 p. m." y confirma el registro. | Su perfil queda activo, se muestra la confirmación con esos tres datos y Jorge aparece en el catálogo de "Reparación de urgencia" en Cartago. |
| **FA-01a:** Jorge indica zona y disponibilidad, pero confirma el registro sin seleccionar categoría. | El perfil no se activa y el sistema informa que falta la categoría. |
| **FA-01b:** Jorge selecciona la categoría "Reparación de urgencia" e indica disponibilidad, pero confirma sin zona de cobertura. | El perfil no se activa y el sistema informa que falta la zona de cobertura. |
| **FA-02:** Jorge, con perfil activo, cambia su disponibilidad a "lunes a domingo, de 6:00 a. m. a 10:00 p. m.". | El perfil muestra la nueva disponibilidad, sigue activo y conserva la misma categoría y zona. |
| **FA-03:** Jorge llena el formulario y cancela antes de confirmar. | No se crea ningún perfil y Jorge no aparece en el catálogo. |

---

**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-09-19