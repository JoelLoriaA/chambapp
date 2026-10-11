# Plantilla de Caso de Uso

## Título del Caso de Uso
CU-04 — Seleccionar y confirmar prestador

## Descripción
Permite al Cliente visualizar la lista de prestadores que respondieron a su solicitud, compararlos y seleccionar directamente a uno para confirmar el servicio, sin necesidad de un tercero que gestione la contratación. Al confirmar, el servicio pasa a estado "Confirmado" y el Cliente y el Prestador de Servicio seleccionado pueden ver los datos de contacto del otro.

Atiende el requerimiento funcional RF-05 (Seleccionar y confirmar prestador, Problema 3).

## Actores
- **Primarios**: Cliente
- **Secundarios**: Prestador de Servicio

## Precondiciones
- El Cliente publicó una solicitud de servicio (CU-01) que se encuentra en estado "Pendiente".
- Al menos un Prestador de Servicio respondió a la solicitud (CU-03), salvo en el caso descrito en FA-02.

## Postcondiciones
**Éxito (flujo principal):**
- El servicio queda en estado "Confirmado" con un único Prestador de Servicio asignado.
- El Prestador de Servicio seleccionado fue notificado de la confirmación.
- Los demás prestadores que respondieron a la solicitud quedan descartados.
- El Cliente y el Prestador de Servicio seleccionado pueden ver el teléfono y la ubicación exacta del otro.

**Falla o cancelación (FA-02):**
- La solicitud continúa en estado "Pendiente", sin ningún prestador asignado.

**Falla o cancelación (FA-04):**
- El servicio se mantiene en estado "Confirmado" con el prestador original y no se asigna ningún otro prestador.

## Flujo Principal
1. El Cliente abre su solicitud publicada.
2. El sistema muestra la lista de prestadores que respondieron, con el nombre, la calificación promedio y la tarifa propuesta de cada uno.
3. El Cliente compara a los prestadores de la lista.
4. El Cliente selecciona al prestador que prefiere.
5. El sistema muestra el resumen de la selección (prestador, categoría de servicio y tarifa) y solicita la confirmación del Cliente.
6. El Cliente confirma al prestador seleccionado.
7. El sistema cambia el estado del servicio a "Confirmado" y notifica al Prestador de Servicio seleccionado.
8. El sistema descarta a los demás prestadores que respondieron a la solicitud.
9. El Cliente observa el teléfono y la ubicación exacta del Prestador de Servicio seleccionado.
10. El Prestador de Servicio seleccionado recibe la notificación de confirmación y observa el teléfono y la ubicación exacta del Cliente.

## Flujos Alternativos
### FA-01: El Cliente no confirma la selección
1. El Cliente selecciona la opción de volver en lugar de confirmar el resumen (paso 6 del flujo principal).
2. El sistema mantiene la solicitud en estado "Pendiente" con la lista de prestadores intacta.
3. El sistema no notifica a ningún prestador.
4. El caso de uso continúa en el paso 3 del flujo principal.

### FA-02: Ningún prestador ha respondido todavía
1. El Cliente abre su solicitud publicada (paso 1 del flujo principal).
2. El sistema informa que aún no hay prestadores que hayan respondido y mantiene la solicitud en estado "Pendiente".
3. El caso de uso termina; el Cliente puede volver a abrir la solicitud más tarde.

### FA-03: El prestador seleccionado ya no está disponible
1. El Cliente confirma al prestador seleccionado (paso 6 del flujo principal).
2. El sistema informa que el prestador seleccionado ya no está disponible y no confirma el servicio.
3. El sistema muestra nuevamente la lista con los prestadores restantes y la solicitud continúa en estado "Pendiente".
4. El caso de uso continúa en el paso 3 del flujo principal.

### FA-04: El Cliente intenta confirmar un segundo prestador
1. El Cliente abre una solicitud que ya tiene un prestador confirmado.
2. El Cliente intenta seleccionar y confirmar a otro prestador para la misma solicitud.
3. El sistema impide la confirmación e informa que la solicitud ya tiene un prestador confirmado.
4. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-04.png)

## Requerimientos Especiales
- El sistema impide que el Cliente confirme más de un prestador para la misma solicitud (criterio de aceptación de RF-05).
- Al confirmar, el sistema notifica al prestador seleccionado y descarta automáticamente a los demás postulantes (criterio de aceptación de RF-05).
- RS-02: el teléfono y la ubicación exacta del Cliente y del Prestador de Servicio permanecen enmascarados hasta que el servicio cambie a estado "Confirmado".

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-04-seleccionar-y-confirmar-prestador.feature`](../04-pruebas/CU-04-seleccionar-y-confirmar-prestador.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Andrea Chaves Rojas, con la solicitud SOL-0217 (Reparación de urgencia, Cartago) y tres prestadores que respondieron, selecciona a Jorge Brenes Campos y confirma. | El servicio SRV-0217 queda "Confirmado" con Jorge; Jorge es notificado; Luis Mora Solano y Marco Solís Vega quedan descartados; Andrea y Jorge ven el teléfono y la ubicación del otro. |
| **FA-01:** Andrea selecciona a Jorge y vuelve sin confirmar. | La solicitud sigue "Pendiente", la lista conserva a los tres prestadores y nadie recibe notificación. |
| **FA-02:** Andrea abre la solicitud SOL-0220 (Flete, Turrialba) sin respuestas. | El sistema informa que aún no hay respuestas y la solicitud sigue "Pendiente". |
| **FA-03:** Jorge cambió su disponibilidad a no disponible tras responder y Andrea intenta confirmarlo. | El servicio no se confirma, se informa que Jorge no está disponible y se muestra la lista con Luis y Marco. |
| **FA-04:** Con el servicio SRV-0217 ya confirmado con Jorge, Andrea intenta confirmar a Luis Mora Solano. | El sistema lo impide, informa que ya hay un prestador confirmado y el servicio sigue con Jorge. |

---

**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-09-19