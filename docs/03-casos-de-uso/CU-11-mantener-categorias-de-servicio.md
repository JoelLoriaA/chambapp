# Caso de Uso

## Título del Caso de Uso
CU-11 — Mantener categorías de servicio

## Descripción
Permite al Administrador de la Plataforma crear, modificar y desactivar las categorías de servicio. Cada categoría tiene un nombre, una tarifa mínima, una tarifa máxima y un porcentaje de comisión. Las categorías activas son las que el Cliente elige al publicar una solicitud (CU-01) y el Prestador de Servicio al registrar su perfil (CU-02); sus tarifas forman el rango de tarifa estimada y su porcentaje es el que se usa para calcular la comisión (CU-07).

El flujo principal describe la creación de una categoría; la modificación y la desactivación se describen en FA-01 y FA-02.

Atiende el requerimiento funcional [RF-12](../02-requerimientos/funcionales/RF-12-mantener-categorias-de-servicio.md) (Mantener categorías de servicio, Problema 2).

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
- Se despliega un banner de éxito (*toast* verde) confirmando la creación de la categoría.

**Modificación (FA-01):**
- La categoría conserva los nuevos valores, que se aplican solo a las solicitudes publicadas después del cambio.
- Se muestra una nota informativa o etiqueta azul advirtiendo que el cambio no afectará las solicitudes ya vigentes (independencia temporal).
- Se despliega una ventana de confirmación explícita (diálogo modal de doble paso) antes de aplicar cambios tarifarios de alto impacto, y un banner de éxito al finalizar.

**Desactivación (FA-02):**
- La categoría deja de ofrecerse al publicar solicitudes y al registrar perfiles, y las solicitudes ya publicadas la conservan.
- Se muestra un aviso contextual de prevención que advierte sobre clics accidentales si la categoría posee solicitudes en curso.

**Falla o cancelación (FA-03 al FA-05):**
- Las categorías se mantienen sin cambios y se despliegan mensajes de error de validación claros.

## Flujo Principal
1. El **Administrador de la Plataforma** selecciona la opción de mantener categorías de servicio.
2. El sistema muestra la lista de categorías con su nombre, su tarifa mínima, su tarifa máxima, su porcentaje de comisión y su estado.
3. El **Administrador de la Plataforma** selecciona la opción de crear una categoría.
4. El **Administrador de la Plataforma** indica el nombre, la tarifa mínima, la tarifa máxima y el porcentaje de comisión.
5. El **Administrador de la Plataforma** confirma la creación.
6. El sistema valida que los cuatro datos estén completos, que la tarifa mínima sea mayor que ₡0, que la tarifa máxima no sea menor que la mínima, que el porcentaje de comisión esté entre 0 % y 100 % y que el nombre no pertenezca a otra categoría.
7. El sistema registra la categoría en estado activo, la muestra en la lista y despliega una confirmación visual de éxito (*toast* verde).

## Flujos Alternativos
### FA-01: El Administrador de la Plataforma modifica una categoría
1. El **Administrador de la Plataforma** selecciona una categoría existente y la opción de modificarla (paso 3 del flujo principal).
2. El sistema muestra los valores actuales de la categoría junto con una nota o etiqueta azul visible que advierte: *"Nota: Los cambios en las tarifas o comisiones se aplicarán únicamente a las solicitudes a partir de este momento"*.
3. El **Administrador de la Plataforma** cambia uno o varios de los valores y solicita guardar.
4. El sistema despliega un **diálogo modal de confirmación explícita de doble paso** para prevenir modificaciones tarifarias accidentales de alto impacto.
5. El **Administrador de la Plataforma** confirma explícitamente en el diálogo modal.
6. El caso de uso continúa en el paso 5 del flujo principal, y en el paso 7 el sistema guarda los nuevos valores, muestra un banner de éxito y aplica la regla de independencia temporal.

### FA-02: El Administrador de la Plataforma desactiva una categoría
1. El **Administrador de la Plataforma** selecciona una categoría activa y la opción de desactivarla (paso 3 del flujo principal).
2. El sistema despliega un aviso contextual de prevención que advierte si la categoría cuenta con solicitudes en curso para evitar clics accidentales.
3. El **Administrador de la Plataforma** confirma la desactivación en el aviso.
4. El sistema marca la categoría como inactiva, deja de ofrecerla al publicar solicitudes y al registrar perfiles, y mantiene la categoría en las solicitudes ya publicadas.
5. El caso de uso termina.

### FA-03: Faltan datos o los valores no son válidos
1. El sistema detecta en el paso 6 del flujo principal que falta alguno de los cuatro datos, que la tarifa mínima es menor o igual a ₡0, que la tarifa máxima es menor que la mínima o que el porcentaje de comisión está fuera del rango de 0 % a 100 %.
2. El sistema no guarda la categoría, resalta los campos afectados e informa con mensajes de error de validación específicos cuál de los datos es incorrecto.
3. El **Administrador de la Plataforma** corrige el dato.
4. El caso de uso continúa en el paso 5 del flujo principal.

### FA-04: El nombre ya pertenece a otra categoría
1. El sistema detecta en el paso 6 del flujo principal que existe otra categoría con el mismo nombre.
2. El sistema no guarda la categoría, marca el campo con un error e informa mediante un mensaje de validación que el nombre ya está en uso.
3. El **Administrador de la Plataforma** indica otro nombre.
4. El caso de uso continúa en el paso 5 del flujo principal.

### FA-05: El Administrador de la Plataforma cancela la operación
1. El **Administrador de la Plataforma** cancela la creación, la modificación o la desactivación antes de confirmarla (ya sea desde el formulario o desde el modal de confirmación).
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
| **Flujo Principal:** Laura Castro Mora crea la categoría "Desatoro de cañerías" con tarifa mínima ₡15 000, máxima ₡35 000 y comisión 12 %. | La categoría queda activa, se muestra el banner de éxito (*toast* verde) y queda disponible para publicar y registrar perfiles. |
| **FA-01:** Laura cambia la tarifa máxima de "Flete" de ₡50 000 a ₡55 000, visualiza la nota azul de independencia temporal y aprueba en el modal de doble paso. | Las solicitudes nuevas usan ₡55 000; la solicitud SOL-0230, publicada antes, conserva ₡50 000, mostrando el banner de éxito. |
| **FA-02:** Laura desactiva "Desatoro de cañerías", que tiene la solicitud SOL-0233 publicada, usando el aviso contextual de prevención. | La categoría ya no se ofrece al publicar ni registrar perfiles, y SOL-0233 la conserva. |
| **FA-03:** Laura intenta crear una categoría con tarifa mínima ₡40 000 y máxima ₡30 000. | No se guarda, se muestran los mensajes de error de validación indicando que la tarifa máxima no puede ser menor que la mínima. |
| **FA-04:** Laura intenta crear otra categoría llamada "Flete". | No se guarda, se despliega el mensaje de error informando que el nombre ya está en uso. |

---

**Documento Preparado Por:** Jorge Paolo Arellano Maroto  
**Fecha:** 2026-10-19