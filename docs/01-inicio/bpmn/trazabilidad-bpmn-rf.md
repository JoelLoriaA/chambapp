# Modelado del problema con BPMN 2.0 y trazabilidad BPMN → RF

## Procesos modelados

Los tres diagramas modelan la situación actual ("como es hoy", AS-IS),
incluyendo los pasos manuales, los reprocesos y los puntos donde se
pierde información. Ningún diagrama incluye al sistema propuesto como
participante. Cada archivo `.bpmn` es compatible con
[bpmn.io](https://demo.bpmn.io).

Cada participante es una piscina independiente, porque son personas
distintas que no comparten un mismo proceso: lo que pasa de uno a otro
(una llamada, una cotización, el pago) se modela con flujos de mensaje,
y cada piscina tiene sus propios eventos de inicio y de fin. Las
compuertas que dependen de la respuesta del otro participante se
modelan con un evento intermedio de mensaje, y el prestador espera la
confirmación del cliente con una compuerta basada en eventos, porque en
el proceso actual el cliente a veces simplemente no vuelve a responder.

**Proceso 1 — Contratación de limpieza de tanque séptico**
Participantes: Cliente (piscina superior) y Prestador de Servicio
Séptico (piscina inferior). El flujo modela la búsqueda informal por contactos
previos, la negociación verbal de tarifa sin referencia de mercado, y
la posibilidad de que el proceso termine sin servicio si el prestador
no acepta el precio o no responde.

**Proceso 2 — Contratación de flete con cajón**
Participantes: Cliente (piscina superior) y Fletero (piscina inferior). El
flujo modela la publicación informal en grupos de WhatsApp, la
cotización empírica, y la posibilidad de cancelación por no-show del
fletero sin ningún registro de la ausencia.

**Proceso 3 — Contratación de reparación de urgencia**
Participantes: Cliente (piscina superior), Arrendador (piscina
intermedia) y Prestador de reparación de urgencia (piscina inferior). Es el único
proceso de los tres con tres participantes, porque modela
explícitamente la dependencia del intermediario (arrendador) descrita
en el Problema 3. El flujo contempla tanto el camino donde el
arrendador gestiona como el camino donde el cliente busca por cuenta
propia, convergiendo ambos antes de la decisión final de si se consigue
técnico disponible.

| Proceso | Archivo BPMN | Imagen |
|---------|-------------|--------|
| Contratación de limpieza de tanque séptico | [proceso_septico.bpmn](proceso_septico.bpmn) | ![Proceso séptico](proceso_septico.png) |
| Contratación de flete con cajón | [proceso_fletes.bpmn](proceso_fletes.bpmn) | ![Proceso fletes](proceso_fletes.png) |
| Contratación de reparación de urgencia | [proceso_emergencias.bpmn](proceso_emergencias.bpmn) | ![Proceso emergencias](proceso_emergencias.png) |

## Tabla de trazabilidad BPMN → Requerimientos Funcionales

| **RF** | **Elemento del diagrama BPMN** | **Proceso(s)** | **Problema que atiende** |
|--------|-------------------------------|----------------|--------------------------|
| [RF-01](../../02-requerimientos/funcionales/RF-01-publicar-solicitud-de-servicio.md) | Eventos de inicio "Rebalse u olor detectado", "Necesidad de transporte", "Fuga o avería urgente"; actividades "Buscar números de contactos previos" / "Buscar número en WhatsApp o redes" | Los tres procesos | Problema 1 |
| [RF-02](../../02-requerimientos/funcionales/RF-02-registrar-perfil-de-prestador.md) | Actividades "Buscar recomendado por cuenta propia" / "Buscar fontanero barato en contactos" (el prestador solo aparece si el cliente ya lo conoce) | Los tres procesos | Problema 1 |
| [RF-03](../../02-requerimientos/funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md) | Actividades "Llamar por teléfono a prestador", "Enviar detalles de carga por mensaje", "Buscar recomendado por cuenta propia" | Los tres procesos | Problema 1 |
| [RF-04](../../02-requerimientos/funcionales/RF-04-mostrar-tarifa-estimada.md) | Actividades "Calcular tarifa verbal empírica", "Estimar tarifa empíricamente", "Dar cotización de reparación" | Los tres procesos | Problema 2 |
| [RF-05](../../02-requerimientos/funcionales/RF-05-contratar-prestador.md) | Actividades "Notificar avería al arrendador", "Esperar respuesta del arrendador"; compuerta "¿Arrendador gestiona pronto?" | Emergencias | Problema 3 |
| [RF-06](../../02-requerimientos/funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md) | Compuertas "¿Responde llamada?", "¿Acepta precio y fecha?", "¿Llegan a acuerdo?", "¿Fletero llega a tiempo?", "¿Consigue técnico disponible?" (cada una puede desviar el proceso hacia la compuerta de cierre final sin aviso previo al cliente) | Los tres procesos | Problema 2 |
| [RF-07](../../02-requerimientos/funcionales/RF-07-calificar-al-prestador.md) | Actividades "Recibir pago sin entregar comprobante", "Recibir pago sin entregar garantía" | Séptico, Emergencias | Problema 1 |
| [RF-08](../../02-requerimientos/funcionales/RF-08-generar-comprobante-del-servicio.md) | Actividades "Recibir pago sin entregar comprobante", "Recibir pago sin entregar garantía" (el servicio termina sin que quede constancia de lo pagado) | Séptico, Emergencias | Problema 2 |
| [RF-09](../../02-requerimientos/funcionales/RF-09-registrar-cuenta-de-cliente.md) | Actividades "Llamar por teléfono a prestador", "Enviar detalles de carga por mensaje" (el cliente contacta al prestador sin identificarse y no queda registro de quién solicitó el servicio) | Séptico, Fletes | Problema 1 |
| [RF-10](../../02-requerimientos/funcionales/RF-10-iniciar-sesion.md) | Actividad "Llamar por teléfono a prestador" (el prestador atiende a quien lo llame, sin que nadie compruebe quién está al otro lado) | Séptico | Problema 1 |
| [RF-11](../../02-requerimientos/funcionales/RF-11-verificar-prestador.md) | Actividades "Buscar números de contactos previos", "Buscar recomendado por cuenta propia", "Buscar fontanero barato en contactos" (se contrata a un conocido o recomendado, sin que nadie compruebe su identidad) | Séptico, Emergencias | Problema 1 |
| [RF-12](../../02-requerimientos/funcionales/RF-12-mantener-categorias-de-servicio.md) | Actividades "Calcular tarifa verbal empírica", "Estimar tarifa empíricamente", "Dar cotización de reparación" (cada prestador fija el precio sin una referencia común por tipo de servicio) | Los tres procesos | Problema 2 |
| [RF-13](../../02-requerimientos/funcionales/RF-13-consultar-historial-de-servicios.md) | Actividades "Pagar en efectivo o SINPE Móvil", "Pagar tarifa al fletero", "Pagar en efectivo al terminar", "Recibir pago sin entregar comprobante", "Recibir pago sin entregar garantía" (el proceso termina sin que ninguna parte conserve un registro del servicio) | Los tres procesos | Problema 2 |
| [RF-15](../../02-requerimientos/funcionales/RF-15-responder-a-solicitud-de-servicio.md) | Actividades "Explicar problema y pedir cotización", "Calcular tarifa verbal empírica", "Enviar cotización verbal", "Dar cotización de reparación" (la cotización la da un solo prestador, de forma verbal y sin referencia) | Los tres procesos | Problema 1, Problema 2 |
| [RF-14](../../02-requerimientos/funcionales/RF-14-calcular-comision-de-la-plataforma.md) | Actividades "Buscar números de contactos previos", "Buscar recomendado por cuenta propia", "Buscar número en WhatsApp o redes" (el prestador solo consigue clientes por contactos, sin un intermediario que se lo traiga) | Los tres procesos | Problema 4 |
| [RF-16](../../02-requerimientos/funcionales/RF-16-pagar-servicio.md) | Actividades "Pagar en efectivo o SINPE Móvil", "Pagar tarifa al fletero", "Pagar en efectivo al terminar" (el pago se hace directo entre las partes, sin registro del monto ni del servicio) | Los tres procesos | Problema 2, Problema 4 |
| [RF-17](../../02-requerimientos/funcionales/RF-17-liquidar-ganancias-al-prestador.md) | Actividades "Pagar en efectivo o SINPE Móvil", "Pagar tarifa al fletero", "Pagar en efectivo al terminar" (el prestador recibe el pago completo en el momento, y nadie recibe una parte por haberle conseguido el cliente) | Los tres procesos | Problema 4 |
