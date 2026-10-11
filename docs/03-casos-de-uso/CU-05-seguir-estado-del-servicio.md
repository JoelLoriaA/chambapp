# Plantilla de Caso de Uso
 
## Título del Caso de Uso
CU-05 — Seguir estado del servicio
 
## Descripción
Permite al Prestador de Servicio registrar el avance del servicio confirmado y al Cliente seguirlo. El servicio recorre los estados "Confirmado", "En camino", "En ejecución" y "Completado"; puede pasar a "Cancelado" por decisión de cualquiera de las dos partes antes de completarse. Cada cambio es visible para ambos y notificado al Cliente.
 
Atiende el requerimiento funcional RF-06 (Registrar y mostrar estado del servicio, Problema 2).
 
## Actores
- **Primarios**: Cliente, Prestador de Servicio
- **Secundarios**: Ninguno
## Precondiciones
- El servicio se encuentra en estado "Confirmado" (CU-04 completado).
- El Cliente y el Prestador de Servicio tienen la aplicación instalada y en funcionamiento.
## Postcondiciones
**Éxito (flujo principal):**
- El servicio queda en estado "Completado", visible para el Cliente y el Prestador de Servicio.
- El Cliente recibió una notificación por cada cambio de estado.
- El Cliente puede calificar el servicio (CU-06) y se genera el comprobante de la transacción (CU-07).
**Falla o cancelación (FA-01, FA-02):**
- El servicio queda en estado "Cancelado" con la fecha y hora de la cancelación, sin importar quién la originó.
- La otra parte recibió la notificación de la cancelación.
- No se genera comisión ni comprobante, porque el servicio no llegó a "Completado".
## Flujo Principal
1. El Prestador de Servicio abre el servicio que se encuentra en estado "Confirmado".
2. El sistema muestra al Prestador de Servicio el estado actual del servicio.
3. El Prestador de Servicio registra que va "En camino" hacia el lugar del servicio.
4. El sistema muestra el estado "En camino" al Prestador de Servicio y al Cliente, y notifica el cambio al Cliente.
5. El Cliente abre el servicio y observa el estado "En camino".
6. El Prestador de Servicio registra que inició el trabajo ("En ejecución").
7. El sistema muestra el estado "En ejecución" al Prestador de Servicio y al Cliente, y notifica el cambio al Cliente.
8. El Prestador de Servicio registra que terminó el trabajo ("Completado").
9. El sistema muestra el estado "Completado" al Prestador de Servicio y al Cliente, y notifica el cambio al Cliente.
10. El Cliente observa el estado "Completado" y puede continuar con la calificación del servicio (CU-06).
## Flujos Alternativos
### FA-01: El Cliente cancela el servicio
1. El Cliente abre un servicio que aún no está en estado "Completado" ni "Cancelado".
2. El Cliente selecciona la opción de cancelar el servicio.
3. El sistema solicita la confirmación de la cancelación.
4. El Cliente confirma la cancelación.
5. El sistema registra el estado "Cancelado" con la fecha y hora de la cancelación y lo muestra al Cliente y al Prestador de Servicio.
6. El Prestador de Servicio recibe la notificación de la cancelación.
7. El caso de uso termina.
### FA-02: El Prestador de Servicio cancela el servicio
1. El Prestador de Servicio abre un servicio que aún no está en estado "Completado" ni "Cancelado".
2. El Prestador de Servicio selecciona la opción de cancelar el servicio.
3. El sistema solicita la confirmación de la cancelación.
4. El Prestador de Servicio confirma la cancelación.
5. El sistema registra el estado "Cancelado" con la fecha y hora de la cancelación y lo muestra al Prestador de Servicio y al Cliente.
6. El Cliente recibe la notificación de la cancelación.
7. El caso de uso termina.
### FA-03: El Prestador de Servicio intenta registrar un estado fuera de secuencia
1. El Prestador de Servicio abre el servicio en estado "Confirmado" (paso 1 del flujo principal).
2. El Prestador de Servicio intenta registrar un estado que no es el siguiente en la secuencia (por ejemplo, "Completado").
3. El sistema no registra el cambio, informa cuál es el siguiente estado permitido y mantiene el estado actual.
4. El caso de uso continúa en el paso 3 del flujo principal.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-05.png)

## Requerimientos Especiales
- El sistema registra y muestra cada cambio de estado al Cliente y al Prestador de Servicio en un plazo no mayor a 5 segundos (RF-06).
- El Cliente recibe una notificación ante cada cambio de estado (criterio de aceptación de RF-06).
- Toda cancelación, sin importar quién la origine, queda registrada con marca de tiempo (criterio de aceptación de RF-06).
- RS-01: la plataforma mantiene un tiempo de actividad mínimo del 99.0 % entre las 6:00 a. m. y las 10:00 p. m., hora de Costa Rica.
## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-05-seguir-estado-del-servicio.feature`](../04-pruebas/CU-05-seguir-estado-del-servicio.feature).
 
| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal (1 de 3):** Con el servicio SRV-0217 "Confirmado", Jorge Brenes Campos registra "En camino". | En menos de 5 segundos, Jorge y Andrea Chaves Rojas ven "En camino" y Andrea recibe una notificación con ese cambio. |
| **Flujo Principal (2 de 3):** Con SRV-0217 "En camino", Jorge registra "En ejecución". | En menos de 5 segundos, Jorge y Andrea ven "En ejecución" y Andrea recibe una notificación con ese cambio. |
| **Flujo Principal (3 de 3):** Con SRV-0217 "En ejecución" y tarifa final de ₡25 000, Jorge registra "Completado". | En menos de 5 segundos, Jorge y Andrea ven "Completado", Andrea recibe la notificación y el comprobante de SRV-0217 está disponible en menos de 5 segundos. |
| **FA-01:** Andrea cancela y confirma la cancelación del servicio SRV-0217 estando "En camino", a las 9:42 a. m. del 20-09-2026. | El servicio queda "Cancelado", con marca de tiempo 2026-09-20 09:42, visible para ambos; Jorge recibe la notificación y no se genera comisión ni comprobante. |
| **FA-02:** Jorge cancela y confirma la cancelación del servicio SRV-0230 estando "Confirmado", a las 2:15 p. m. del 20-09-2026. | El servicio queda "Cancelado", con marca de tiempo 2026-09-20 14:15, visible para ambos; el Cliente recibe la notificación y no se genera comisión ni comprobante. |
| **FA-03:** Jorge intenta registrar "Completado" en un servicio que está "Confirmado". | El cambio no se registra, el estado sigue "Confirmado" y el sistema informa que el siguiente estado permitido es "En camino". |
 
---
 
**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-09-19
 