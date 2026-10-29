# Caso de Uso

## Título del Caso de Uso
CU-14 — Editar disponibilidad

## Descripción
Permite al Prestador de Servicio con perfil activo cambiar su disponibilidad horaria, es decir, los días y el horario en que atiende servicios, sin modificar sus categorías ni su zona de cobertura.

Atiende el requerimiento funcional [RF-02](../02-requerimientos/funcionales/RF-02-registrar-perfil-de-prestador.md) (Registrar perfil de prestador, Problema 1).

Issue de construcción: [#24](https://github.com/JoelLoriaA/chambapp-if6100/issues/24).

## Actores
- **Primarios**: Prestador de Servicio
- **Secundarios**: Ninguno

## Precondiciones
- El Prestador de Servicio tiene una sesión iniciada (CU-09).
- El perfil del Prestador de Servicio está en estado "Activo" (CU-10), salvo en el caso descrito en FA-01.

## Postcondiciones
**Éxito (flujo principal):**
- La disponibilidad horaria del perfil queda actualizada.
- El perfil sigue en estado "Activo" con las mismas categorías y la misma zona de cobertura.

**Sin cambios (FA-01, FA-02 y FA-03):**
- La disponibilidad horaria del perfil no cambia.

## Flujo Principal
1. El **Prestador de Servicio** selecciona la opción de editar su disponibilidad.
2. El sistema muestra la disponibilidad horaria actual: los días y el horario de atención.
3. El **Prestador de Servicio** indica los días y el horario nuevos.
4. El **Prestador de Servicio** confirma el cambio.
5. El sistema valida que se indicó al menos un día y que la hora de fin es posterior a la hora de inicio.
6. El sistema guarda la disponibilidad nueva y la muestra al **Prestador de Servicio**.

## Flujos Alternativos
### FA-01: El perfil no está activo
1. El **Prestador de Servicio** selecciona la opción de editar su disponibilidad mientras su perfil está en estado "Pendiente de verificación" o "Rechazado" (paso 1 del flujo principal).
2. El sistema no permite la edición e informa que la disponibilidad solo se puede modificar con el perfil activo.
3. El caso de uso termina.

### FA-02: Disponibilidad inválida
1. El **Prestador de Servicio** confirma una disponibilidad sin ningún día o con una hora de fin igual o anterior a la hora de inicio (paso 5 del flujo principal).
2. El sistema no guarda el cambio e indica cuál dato debe corregir.
3. El caso de uso continúa en el paso 3 del flujo principal.

### FA-03: El Prestador de Servicio sale sin confirmar
1. El **Prestador de Servicio** sale de la edición sin confirmar el cambio (entre los pasos 2 y 4 del flujo principal).
2. El sistema descarta los datos indicados y conserva la disponibilidad anterior.
3. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-14.png)

## Requerimientos Especiales
- Solo el Prestador de Servicio con perfil en estado "Activo" puede modificar su disponibilidad horaria (criterio de aceptación de RF-02).
- Editar la disponibilidad no cambia las categorías, la zona de cobertura ni el estado del perfil.
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md): cada Prestador de Servicio solo puede modificar la disponibilidad de su propio perfil.

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-14-editar-disponibilidad.feature`](../04-pruebas/CU-14-editar-disponibilidad.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Jorge Brenes Campos, con perfil activo y disponibilidad "lunes a sábado, de 7:00 a. m. a 6:00 p. m.", la cambia a "lunes a domingo, de 6:00 a. m. a 10:00 p. m." y confirma. | El perfil muestra la nueva disponibilidad, sigue activo y conserva su categoría y su zona. |
| **FA-01:** Daniela Rojas Brenes, con perfil "Pendiente de verificación", intenta editar su disponibilidad. | No se permite la edición y se informa que el perfil debe estar activo. |
| **FA-02:** Jorge indica "de 6:00 p. m. a 7:00 a. m." y confirma. | No se guarda el cambio y se indica que la hora de fin debe ser posterior a la de inicio. |
| **FA-03:** Jorge cambia los días y sale sin confirmar. | Se conserva la disponibilidad "lunes a sábado, de 7:00 a. m. a 6:00 p. m.". |

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-10-24
