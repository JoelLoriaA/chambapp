# Plantilla de Caso de Uso
 
## Título del Caso de Uso
CU-07 — Consultar comisiones y comprobantes
 
## Descripción
Permite al Administrador de la Plataforma consultar las comisiones cobradas por los servicios en estado "Completado" y ver o descargar el comprobante de transacción de cada uno. El Cliente y el Prestador de Servicio también pueden acceder al comprobante de los servicios en los que participaron.
 
Atiende el requerimiento funcional RF-08 (Calcular comisión y generar comprobante, Problema 2).
 
## Actores
- **Primarios**: Administrador de la Plataforma
- **Secundarios**: Cliente, Prestador de Servicio
## Precondiciones
- El Administrador de la Plataforma tiene acceso a la aplicación con su rol de administración.
- Existe al menos un servicio en estado "Completado" (CU-05 completado), para el cual el comprobante ya fue generado.
## Postcondiciones
**Éxito (flujo principal):**
- El Administrador de la Plataforma obtuvo el listado de comisiones del rango consultado, con el total de comisiones.
- El Administrador de la Plataforma obtuvo el comprobante del servicio seleccionado en formato digital.
- La consulta no modifica ningún servicio, comisión ni comprobante.
**Éxito (FA-03):**
- El Cliente obtuvo el comprobante de un servicio en el que participó.
**Éxito (FA-04):**
- El Prestador de Servicio obtuvo el comprobante de un servicio en el que participó.
## Flujo Principal
1. El Administrador de la Plataforma abre la opción de comisiones y comprobantes.
2. El Administrador de la Plataforma indica un rango de fechas y, opcionalmente, una categoría de servicio.
3. El sistema muestra los servicios en estado "Completado" dentro del rango, con su categoría, tarifa final, comisión cobrada y fecha, junto con el total de comisiones del rango.
4. El Administrador de la Plataforma selecciona un servicio del listado.
5. El sistema muestra el comprobante del servicio con su categoría, tarifa final, comisión cobrada y fecha.
6. El Administrador de la Plataforma descarga el comprobante en formato digital.
7. El Administrador de la Plataforma obtiene el archivo del comprobante.
## Flujos Alternativos
### FA-01: No hay servicios completados en el rango
1. El Administrador de la Plataforma indica un rango de fechas en el que no hay servicios en estado "Completado" (paso 2 del flujo principal).
2. El sistema informa que no hay servicios completados en ese rango y muestra un total de comisiones de ₡0.
3. El Administrador de la Plataforma modifica el rango de fechas.
4. El caso de uso continúa en el paso 3 del flujo principal.
### FA-02: Rango de fechas inválido
1. El Administrador de la Plataforma indica una fecha de inicio posterior a la fecha de fin (paso 2 del flujo principal).
2. El sistema no muestra resultados e informa que la fecha de inicio no puede ser posterior a la fecha de fin.
3. El Administrador de la Plataforma corrige el rango de fechas.
4. El caso de uso continúa en el paso 3 del flujo principal.
### FA-03: El Cliente consulta su comprobante
1. El Cliente abre un servicio en el que participó y que está en estado "Completado".
2. El sistema muestra el comprobante del servicio con su categoría, tarifa final, comisión cobrada y fecha.
3. El Cliente descarga el comprobante en formato digital.
4. El caso de uso termina.
### FA-04: El Prestador de Servicio consulta su comprobante
1. El Prestador de Servicio abre un servicio en el que participó y que está en estado "Completado".
2. El sistema muestra el comprobante del servicio con su categoría, tarifa final, comisión cobrada y fecha.
3. El Prestador de Servicio descarga el comprobante en formato digital.
4. El caso de uso termina.
## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-07.png)

 
## Requerimientos Especiales
- El comprobante se genera en menos de 5 segundos después de que el estado del servicio cambie a "Completado" (criterio de aceptación de RF-08).
- El comprobante incluye categoría de servicio, tarifa final, comisión cobrada y fecha (criterio de aceptación de RF-08).
- El comprobante es accesible para el Cliente, el Prestador de Servicio y el Administrador de la Plataforma, y es descargable en formato digital (RF-08).
- Los montos se expresan en colones (₡).
## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-07-consultar-comisiones-y-comprobantes.feature`](../04-pruebas/CU-07-consultar-comisiones-y-comprobantes.feature).
 
| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** El Administrador filtra del 2026-09-01 al 2026-09-15 y abre el comprobante del servicio SRV-0103 (Flete, ₡35 000). | Se listan 3 servicios completados con un total de ₡12 000 en comisiones; el comprobante de SRV-0103 muestra "Flete", ₡35 000, ₡3 500 y 2026-09-03, y se descarga. |
| **FA-01:** El Administrador filtra del 2026-08-01 al 2026-08-15, sin servicios completados. | Se informa que no hay servicios completados y el total mostrado es ₡0. |
| **FA-02:** El Administrador indica inicio 2026-09-15 y fin 2026-09-01. | No se muestran resultados y se informa que la fecha de inicio no puede ser posterior a la de fin. |
| **FA-03:** María Fernanda Solano Mora (Cliente) abre el servicio SRV-0103 y descarga el comprobante. | Ve el comprobante con "Flete", ₡35 000, ₡3 500 y 2026-09-03, y obtiene el archivo digital. |
| **FA-04:** Óscar Ureña Barrantes (Prestador de Servicio) abre el servicio SRV-0103 y descarga el comprobante. | Ve el comprobante con "Flete", ₡35 000, ₡3 500 y 2026-09-03, y obtiene el archivo digital. |
 
---
 
**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-09-19