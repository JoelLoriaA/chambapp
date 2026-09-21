# Proyecto Práctico — Entregable 1 (PC1 · Fase de Inicio)

**Universidad de Costa Rica · Sede del Atlántico · Recinto de Paraíso**  
**Curso:** IF-6100 — Análisis y Diseño de Software  
**Profesor:** MSc. Leonardo Camacho Navarro  
**Ciclo:** II Ciclo 2026  
**Grupo:** [por confirmar]  
**Integrantes:**

- Joel Loría Arcia
- Jorge Paolo Arellano Maroto
- Emanuel Bolívar Araya Sanabria

---

## Sobre este documento

Este archivo es el punto de entrada del entregable. Cada sección enlaza
al artefacto correspondiente dentro del repositorio. La cadena de
trazabilidad que conecta todos los artefactos es:

> proceso actual (BPMN) → problema → requerimiento funcional → caso de uso → escenario de prueba

---

## 1. Descripción del problema y visión del sistema

### Situación actual

En Costa Rica, la contratación de servicios de limpieza de tanque séptico, transporte de carga (flete) y reparaciones de urgencia en el hogar (fontanería, electricidad menor, carpintería, albañilería y jardinería de urgencia) opera casi exclusivamente mediante redes de referidos informales: boca en boca o grupos de WhatsApp. No existe una plataforma centralizada que conecte a prestadores independientes con clientes; el proceso de contratación depende del azar o de contactos previos.

Existen prestadores formales de gran tamaño en el sector séptico (por ejemplo, Tanques Irazú), pero la gran mayoría de prestadores individuales, en las tres categorías, operan sin visibilidad digital, sin historial verificable y sin ningún mecanismo directo para captar nuevos clientes.

Existe además una figura informal generalista conocida coloquialmente como "marido de alquiler", que ofrece una variedad de reparaciones menores del hogar sin especializarse en la atención inmediata. ChambApp se diferencia de ese modelo al enfocarse específicamente en solicitudes que requieren respuesta con carácter de urgencia.

### Problema a resolver

El problema general se divide en tres componentes concretos, cada uno con evidencia propia y trazable hacia los requerimientos y casos de uso definidos más adelante.

**Problema 1 — Descubrimiento y confianza**

Los clientes carecen de una vía confiable para encontrar un prestador disponible ante una necesidad de limpieza séptica, transporte de carga o reparación de urgencia, comparar una tarifa de referencia y validar la calidad del servicio antes de contratar.

**Problema 2 — Confiabilidad operativa y transparencia de tarifa**

Los clientes experimentan ausencias o cancelaciones de última hora, tarifas arbitrarias impuestas sin referencia de mercado, y nula trazabilidad o comprobante del servicio prestado.

**Problema 3 — Dependencia de un intermediario sin comunicación directa**

Los clientes que alquilan vivienda carecen de un medio de comunicación directa con el prestador del servicio, dependiendo por completo de que el arrendador gestione la contratación, lo que genera demoras y contradicciones entre lo que indica el arrendador y lo que indica el prestador.

### Solución propuesta

Se desarrollará una aplicación móvil de intermediación bajo el modelo de oferta y demanda con tarifa dinámica, enfocada en tres categorías de servicio: limpieza de tanque séptico, flete de capacidad media, y reparación de urgencia (fontanería, electricidad menor, carpintería, albañilería y jardinería de urgencia).

El sistema conecta directamente a clientes con prestadores geográficamente disponibles, sin necesidad de un intermediario ajeno al servicio (atiende el Problema 3); muestra una tarifa de referencia antes de confirmar la contratación (atiende el Problema 2); y notifica la disponibilidad real de prestadores verificados en el área (atiende el Problema 1). El sistema además da seguimiento al estado del servicio y cobra una comisión por transacción completada.

Queda fuera del alcance: la ejecución física del servicio, la provisión logística de equipos y herramientas, y la resolución de disputas legales entre las partes.

### Visión del sistema

Para propietarios e inquilinos de vivienda, y pequeñas empresas en Costa Rica, que necesitan contratar con rapidez servicios de limpieza de tanque séptico, transporte de carga liviana o mediana, y reparaciones de urgencia en el hogar, sin depender de referidos informales ni de un intermediario ajeno al servicio, ChambApp es una aplicación móvil de intermediación bajo demanda que conecta directamente a clientes con prestadores verificados, mostrando disponibilidad real y una tarifa de referencia transparente antes de confirmar la contratación.

---

## 2. Modelado del problema con BPMN 2.0

Los tres diagramas modelan la situación actual ("como es hoy", AS-IS),
incluyendo los pasos manuales, los reprocesos y los puntos donde se
pierde información. Ningún diagrama incluye al sistema propuesto como
participante. Cada archivo `.bpmn` es compatible con
[bpmn.io](https://demo.bpmn.io) y los tres procesos convergen en un
único evento de fin, siguiendo la buena práctica indicada en clase.

**Proceso 1 — Contratación de limpieza de tanque séptico**
Participantes: Cliente (lane superior), Prestador de Servicio Séptico
(lane inferior). El flujo modela la búsqueda informal por contactos
previos, la negociación verbal de tarifa sin referencia de mercado, y
la posibilidad de que el proceso termine sin servicio si el prestador
no acepta el precio o no responde.

**Proceso 2 — Contratación de flete con cajón**
Participantes: Cliente (lane superior), Fletero (lane inferior). El
flujo modela la publicación informal en grupos de WhatsApp, la
cotización empírica, y la posibilidad de cancelación por no-show del
fletero sin ningún registro de la ausencia.

**Proceso 3 — Contratación de reparación de urgencia**
Participantes: Cliente (lane superior), Arrendador (lane intermedio),
Prestador de reparación de urgencia (lane inferior). Es el único
proceso de los tres con tres participantes, porque modela
explícitamente la dependencia del intermediario (arrendador) descrita
en el Problema 3. El flujo contempla tanto el camino donde el
arrendador gestiona como el camino donde el cliente busca por cuenta
propia, convergiendo ambos antes de la decisión final de si se consigue
técnico disponible.

| Proceso | Archivo BPMN | Imagen |
|---------|-------------|--------|
| Contratación de limpieza de tanque séptico | [proceso_septico.bpmn](bpmn/proceso_septico.bpmn) | ![Proceso séptico](bpmn/proceso_septico.png) |
| Contratación de flete con cajón | [proceso_fletes.bpmn](bpmn/proceso_fletes.bpmn) | ![Proceso fletes](bpmn/proceso_fletes.png) |
| Contratación de reparación de urgencia | [proceso_emergencias.bpmn](bpmn/proceso_emergencias.bpmn) | ![Proceso emergencias](bpmn/proceso_emergencias.png) |

### Tabla de trazabilidad BPMN → Requerimientos Funcionales

| **RF** | **Elemento del diagrama BPMN** | **Proceso(s)** | **Problema que atiende** |
|--------|-------------------------------|----------------|--------------------------|
| RF-01 | Eventos de inicio "Rebalse u olor detectado", "Necesidad de transporte", "Fuga o avería urgente"; actividades "Buscar números de contactos previos" / "Buscar número en WhatsApp o redes" | Los tres procesos | Problema 1 |
| RF-02 | Actividades "Buscar recomendado por cuenta propia" / "Buscar fontanero barato en contactos" (el prestador solo aparece si el cliente ya lo conoce) | Los tres procesos | Problema 1 |
| RF-03 | Actividades "Llamar por teléfono a prestador", "Enviar detalles de carga por mensaje", "Buscar recomendado por cuenta propia" | Los tres procesos | Problema 1 |
| RF-04 | Actividades "Calcular tarifa verbal empírica", "Estimar tarifa empíricamente", "Dar cotización de reparación" | Los tres procesos | Problema 2 |
| RF-05 | Actividades "Notificar avería al arrendador", "Esperar respuesta del arrendador"; compuerta "¿Arrendador gestiona pronto?" | Emergencias | Problema 3 |
| RF-06 | Compuertas "¿Responde llamada?", "¿Acepta precio y fecha?", "¿Llegan a acuerdo?", "¿Fletero llega a tiempo?", "¿Consigue técnico disponible?" (cada una puede desviar el proceso hacia la compuerta de cierre final sin aviso previo al cliente) | Los tres procesos | Problema 2 |
| RF-07 | Actividades "Recibir pago sin entregar comprobante", "Recibir pago sin entregar garantía" | Séptico, Emergencias | Problema 1 |
| RF-08 | Actividades "Pagar en efectivo o SINPE Móvil", "Pagar tarifa al fletero", "Pagar en efectivo al terminar", "Recibir pago sin entregar comprobante/garantía" | Los tres procesos | Problema 2 |

---

## 3. Requerimientos Funcionales

Cada requerimiento está codificado, es verificable, indica los actores
involucrados y el problema que resuelve.

| Código | Título | Problema |
|--------|--------|----------|
| [RF-01](requerimientos/RF-01.md) | Publicar solicitud de servicio | Problema 1 |
| [RF-02](requerimientos/RF-02.md) | Registrar perfil de prestador | Problema 1 |
| [RF-03](requerimientos/RF-03.md) | Notificar solicitudes a prestadores disponibles | Problema 1 |
| [RF-04](requerimientos/RF-04.md) | Mostrar tarifa estimada | Problema 2 |
| [RF-05](requerimientos/RF-05.md) | Seleccionar y confirmar prestador | Problema 3 |
| [RF-06](requerimientos/RF-06.md) | Registrar y mostrar estado del servicio | Problema 2 |
| [RF-07](requerimientos/RF-07.md) | Calificar al prestador | Problema 1 |
| [RF-08](requerimientos/RF-08.md) | Calcular comisión y generar comprobante | Problema 2 |

---

## 4. Requerimientos Suplementarios

| Código | Título | Categoría FURPS+ |
|--------|--------|-----------------|
| [RS-01](requerimientos/RS-01.md) | Disponibilidad operativa de la plataforma | Fiabilidad — disponibilidad |
| [RS-02](requerimientos/RS-02.md) | Privacidad y retención de contacto hasta confirmación | Fiabilidad — seguridad |

---

## 5. Diagrama de casos de uso

![Diagrama de casos de uso de ChambApp](casos-de-uso/diagrama-cu.png)

El diagrama muestra la frontera del sistema (ChambApp), los tres actores y los
siete casos de uso. La línea continua indica actor primario y la línea
punteada actor secundario. No se usan relaciones `«include»` ni `«extend»`
porque ningún caso de uso reutiliza ni extiende el comportamiento de otro.

---

## 6. Actores

[casos-de-uso/actores.md](casos-de-uso/actores.md)

| Actor | Casos de uso como primario | Casos de uso como secundario |
|-------|----------------------------|------------------------------|
| Cliente | CU-01, CU-04, CU-05, CU-06 | CU-03, CU-07 |
| Prestador de Servicio | CU-02, CU-03, CU-05 | CU-04, CU-07 |
| Administrador de la Plataforma | CU-07 | — |

---

## 7. Detalle de casos de uso

| Código | Nombre | Actor principal | Actores secundarios | RF que atiende |
|--------|--------|-----------------|---------------------|----------------|
| [CU-01](casos-de-uso/CU-01.md) | Publicar solicitud de servicio | Cliente | — | RF-01, RF-04 |
| [CU-02](casos-de-uso/CU-02.md) | Registrar perfil de prestador | Prestador de Servicio | — | RF-02 |
| [CU-03](casos-de-uso/CU-03.md) | Responder a solicitud disponible | Prestador de Servicio | Cliente | RF-03, RF-04 |
| [CU-04](casos-de-uso/CU-04.md) | Seleccionar y confirmar prestador | Cliente | Prestador de Servicio | RF-05 |
| [CU-05](casos-de-uso/CU-05.md) | Seguir estado del servicio | Cliente, Prestador de Servicio | — | RF-06 |
| [CU-06](casos-de-uso/CU-06.md) | Calificar servicio recibido | Cliente | — | RF-07 |
| [CU-07](casos-de-uso/CU-07.md) | Consultar comisiones y comprobantes | Administrador de la Plataforma | Cliente, Prestador de Servicio | RF-08 |

---

## 8. Escenarios de prueba

Cada archivo cubre el flujo principal y todos los flujos alternativos
del caso de uso correspondiente, usando sintaxis Gherkin.

| Caso de uso | RF que atiende | Archivo | Flujos cubiertos |
|-------------|----------------|---------|------------------|
| CU-01 | RF-01, RF-04 | [pruebas/CU-01.feature](pruebas/CU-01.feature) | Principal, FA-01, FA-02, FA-03 |
| CU-02 | RF-02 | [pruebas/CU-02.feature](pruebas/CU-02.feature) | Principal, FA-01, FA-02, FA-03 |
| CU-03 | RF-03, RF-04 | [pruebas/CU-03.feature](pruebas/CU-03.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| CU-04 | RF-05 | [pruebas/CU-04.feature](pruebas/CU-04.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| CU-05 | RF-06 | [pruebas/CU-05.feature](pruebas/CU-05.feature) | Principal (tres cambios de estado), FA-01, FA-02, FA-03 |
| CU-06 | RF-07 | [pruebas/CU-06.feature](pruebas/CU-06.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |
| CU-07 | RF-08 | [pruebas/CU-07.feature](pruebas/CU-07.feature) | Principal, FA-01, FA-02, FA-03, FA-04 |

---

## Pendientes antes de la entrega final

- [ ] Confirmar número de grupo
- [x] Agregar `casos-de-uso/actores.md` (Fase 3 — Emanuel)
- [x] Agregar `casos-de-uso/diagrama-cu.png` (Fase 3 — Emanuel)
- [x] Agregar `casos-de-uso/CU-01.md` a `CU-07.md` (Fase 3 — Emanuel)
- [x] Agregar `pruebas/CU-01.feature` a `CU-07.feature` (Fase 3 — Emanuel)
- [ ] Verificar que todos los enlaces del documento funcionan
- [ ] Revisar trazabilidad completa: BPMN → RF → CU → prueba

---

**Fecha de entrega:** lunes 21 de setiembre de 2026, 5:00 p. m.  
**Asunto del correo:** `IF-6100 · PC1 · Grupo [por confirmar] · ChambApp`