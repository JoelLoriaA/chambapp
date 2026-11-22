# Caso de Uso

## Título del Caso de Uso
CU-11 — Mantener categorías de servicio

## Descripción
Permite al Administrador de la Plataforma crear, modificar y desactivar las categorías de servicio. Cada categoría tiene un nombre, una tarifa mínima, una tarifa máxima y un porcentaje de comisión. Las categorías activas son las que el Cliente elige al publicar una solicitud (CU-01) y el Prestador de Servicio al registrar su perfil (CU-02); sus tarifas forman el rango de tarifa estimada y su porcentaje es el que se usa para calcular la comisión (CU-07).

El flujo principal describe la creación de una categoría; la modificación y la desactivación se describen en FA-01 y FA-02.

Atiende el requerimiento funcional [RF-12](../02-requerimientos/funcionales/RF-12-mantener-categorias-de-servicio.md) (Mantener categorías de servicio, Problema 2).

Issue de construcción: [#21](https://github.com/JoelLoriaA/chambapp-if6100/issues/21).

## Actores
- **Primarios**: Administrador de la Plataforma
- **Secundarios**: Ninguno

## Precondiciones
- El Administrador de la Plataforma tiene una sesión iniciada (CU-09).
- El sistema cuenta con las tres categorías iniciales: limpieza de tanque séptico, flete y reparación de urgencia.

## Postcondiciones
**Éxito (flujo principal):**
- La nueva categoría queda registrada en estado activo con su nombre, su tarifa mínima, su tarifa máxima y su porcentaje de comisión.
- La categoría queda disponible para publicar solicitudes y para registrar perfiles.

**Modificación (FA-01):**
- La categoría conserva los nuevos valores, que se aplican solo a las solicitudes publicadas después del cambio.

**Desactivación (FA-02):**
- La categoría deja de ofrecerse al publicar solicitudes y al registrar perfiles, y las solicitudes ya publicadas la conservan.

**Falla o cancelación (FA-03 a FA-05):**
- Las categorías se mantienen sin cambios.

## Flujo Principal
1. El **Administrador de la Plataforma** selecciona la opción de mantener categorías de servicio.
2. El sistema muestra la lista de categorías con su nombre, su tarifa mínima, su tarifa máxima, su porcentaje de comisión y su estado.
3. El **Administrador de la Plataforma** selecciona la opción de crear una categoría.
4. El **Administrador de la Plataforma** indica el nombre, la tarifa mínima, la tarifa máxima y el porcentaje de comisión.
5. El **Administrador de la Plataforma** confirma la creación.
6. El sistema valida que los cuatro datos estén completos, que el nombre no tenga más de 80 caracteres, que las tarifas y el porcentaje de comisión no tengan más de 2 decimales, que la tarifa mínima sea mayor que ₡0, que la tarifa máxima no sea menor que la mínima, que el porcentaje de comisión esté entre 0 % y 100 % y que el nombre no pertenezca a otra categoría.
7. El sistema registra la categoría en estado activo y la muestra en la lista.

## Flujos Alternativos
### FA-01: El Administrador de la Plataforma modifica una categoría
1. El **Administrador de la Plataforma** selecciona una categoría existente y la opción de modificarla (paso 3 del flujo principal).
2. El sistema muestra los valores actuales de la categoría e informa que los cambios se aplicarán solo a las solicitudes publicadas a partir de ese momento.
3. El **Administrador de la Plataforma** cambia uno o varios de los valores.
4. El caso de uso continúa en el paso 5 del flujo principal, y en el paso 7 el sistema guarda los nuevos valores y los aplica solo a las solicitudes publicadas a partir de ese momento.

### FA-02: El Administrador de la Plataforma desactiva una categoría
1. El **Administrador de la Plataforma** selecciona una categoría activa y la opción de desactivarla (paso 3 del flujo principal).
2. El sistema solicita la confirmación de la desactivación e informa cuántas solicitudes en curso tienen esa categoría.
3. El **Administrador de la Plataforma** confirma la desactivación.
4. El sistema marca la categoría como inactiva, deja de ofrecerla al publicar solicitudes y al registrar perfiles, y mantiene la categoría en las solicitudes ya publicadas.
5. El caso de uso termina.

### FA-03: Faltan datos o los valores no son válidos
1. El sistema detecta en el paso 6 del flujo principal que falta alguno de los cuatro datos, que el nombre tiene más de 80 caracteres, que alguna tarifa o el porcentaje de comisión tiene más de 2 decimales, que la tarifa mínima es menor o igual a ₡0, que la tarifa máxima es menor que la mínima o que el porcentaje de comisión está fuera del rango de 0 % a 100 %.
2. El sistema no guarda la categoría e informa cuál de los datos es incorrecto.
3. El **Administrador de la Plataforma** corrige el dato.
4. El caso de uso continúa en el paso 5 del flujo principal.

### FA-04: El nombre ya pertenece a otra categoría
1. El sistema detecta en el paso 6 del flujo principal que existe otra categoría con el mismo nombre.
2. El sistema no guarda la categoría e informa que el nombre ya está en uso.
3. El **Administrador de la Plataforma** indica otro nombre.
4. El caso de uso continúa en el paso 5 del flujo principal.

### FA-05: El Administrador de la Plataforma cancela la operación
1. El **Administrador de la Plataforma** cancela la creación, la modificación o la desactivación antes de confirmarla.
2. El sistema descarta los cambios.
3. El caso de uso continúa en el paso 2 del flujo principal.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-11.png)

## Requerimientos Especiales
- Las validaciones del paso 6 corresponden a los criterios de aceptación de RF-12.
- Un cambio en la tarifa mínima, en la tarifa máxima o en el porcentaje de comisión no altera las solicitudes ya publicadas (criterio de aceptación de RF-12). Cada solicitud conserva los valores vigentes cuando se publicó, que son los que usan CU-03, CU-07 y CU-16.
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), punto 2: el mantenimiento de categorías está disponible solo para el Administrador de la Plataforma.

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-11-mantener-categorias-de-servicio.feature`](../04-pruebas/CU-11-mantener-categorias-de-servicio.feature).

Valores iniciales de las categorías usados en todos los escenarios de prueba del proyecto:

| Categoría | Tarifa mínima | Tarifa máxima | Comisión |
|-----------|---------------|---------------|----------|
| Limpieza de tanque séptico | ₡60 000 | ₡120 000 | 10 % |
| Flete | ₡25 000 | ₡50 000 | 12 % |
| Reparación de urgencia | ₡20 000 | ₡45 000 | 15 % |

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Laura Castro Mora crea la categoría "Desatoro de cañerías" con tarifa mínima ₡15 000, máxima ₡35 000 y comisión 12 %. | La categoría queda activa y disponible para publicar solicitudes y registrar perfiles. |
| **FA-01:** Laura cambia la tarifa máxima de "Flete" de ₡50 000 a ₡55 000. | Las solicitudes nuevas de flete usan ₡55 000; la solicitud SOL-0230, publicada antes, conserva ₡50 000. |
| **FA-02:** Laura desactiva "Desatoro de cañerías", que tiene la solicitud SOL-0233 publicada. | La categoría ya no se ofrece al publicar ni al registrar perfiles, y SOL-0233 la conserva. |
| **FA-03:** Laura intenta crear una categoría con tarifa mínima ₡40 000 y máxima ₡30 000. | No se guarda y se informa que la tarifa máxima no puede ser menor que la mínima. |
| **FA-03:** Laura intenta crear una categoría con un nombre de 81 caracteres, la tarifa mínima ₡30 000, la tarifa máxima ₡60 000 y la comisión 12 %. | No se guarda y se informa que el nombre no puede tener más de 80 caracteres. |
| **FA-03:** Laura intenta crear la categoría "Mudanza local" con la tarifa mínima ₡30 000, la tarifa máxima ₡60 000,555 y la comisión 12 %. | No se guarda y se informa que las tarifas y el porcentaje de comisión admiten como máximo 2 decimales. |
| **FA-04:** Laura intenta crear otra categoría llamada "Flete". | No se guarda y se informa que el nombre ya está en uso. |

---

**Documento Preparado Por:** Jorge Paolo Arellano Maroto  
**Fecha:** 2026-10-19
