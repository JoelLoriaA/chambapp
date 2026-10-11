# Descripción del problema y visión del sistema

## Situación actual

En Costa Rica, la contratación de servicios de limpieza de tanque séptico, transporte de carga (flete) y reparaciones de urgencia en el hogar (fontanería, electricidad menor, carpintería, albañilería y jardinería de urgencia) opera casi exclusivamente mediante redes de referidos informales: boca en boca o grupos de WhatsApp. No existe una plataforma centralizada que conecte a prestadores independientes con clientes; el proceso de contratación depende del azar o de contactos previos.

Existen prestadores formales de gran tamaño en el sector séptico (por ejemplo, Tanques Irazú), pero la gran mayoría de prestadores individuales, en las tres categorías, operan sin visibilidad digital, sin historial verificable y sin ningún mecanismo directo para captar nuevos clientes.

Existe además una figura informal generalista conocida coloquialmente como "marido de alquiler", que ofrece una variedad de reparaciones menores del hogar sin especializarse en la atención inmediata. ChambApp se diferencia de ese modelo al enfocarse específicamente en solicitudes que requieren respuesta con carácter de urgencia.

## Problema a resolver

El problema general se divide en tres componentes concretos, cada uno con evidencia propia y trazable hacia los requerimientos y casos de uso definidos más adelante.

**Problema 1 — Descubrimiento y confianza**

Los clientes carecen de una vía confiable para encontrar un prestador disponible ante una necesidad de limpieza séptica, transporte de carga o reparación de urgencia, comparar una tarifa de referencia y validar la calidad del servicio antes de contratar.

**Problema 2 — Confiabilidad operativa y transparencia de tarifa**

Los clientes experimentan ausencias o cancelaciones de última hora, tarifas arbitrarias impuestas sin referencia de mercado, y nula trazabilidad o comprobante del servicio prestado.

**Problema 3 — Dependencia de un intermediario sin comunicación directa**

Los clientes que alquilan vivienda carecen de un medio de comunicación directa con el prestador del servicio, dependiendo por completo de que el arrendador gestione la contratación, lo que genera demoras y contradicciones entre lo que indica el arrendador y lo que indica el prestador.

## Solución propuesta

Se desarrollará una aplicación móvil de intermediación bajo el modelo de oferta y demanda con tarifa dinámica, enfocada en tres categorías de servicio: limpieza de tanque séptico, flete de capacidad media, y reparación de urgencia (fontanería, electricidad menor, carpintería, albañilería y jardinería de urgencia).

El sistema conecta directamente a clientes con prestadores geográficamente disponibles, sin necesidad de un intermediario ajeno al servicio (atiende el Problema 3); muestra una tarifa de referencia antes de confirmar la contratación (atiende el Problema 2); y notifica la disponibilidad real de prestadores verificados en el área (atiende el Problema 1). El sistema además da seguimiento al estado del servicio y cobra una comisión por transacción completada.

Queda fuera del alcance: la ejecución física del servicio, la provisión logística de equipos y herramientas, y la resolución de disputas legales entre las partes.

## Visión del sistema

Para propietarios e inquilinos de vivienda, y pequeñas empresas en Costa Rica, que necesitan contratar con rapidez servicios de limpieza de tanque séptico, transporte de carga liviana o mediana, y reparaciones de urgencia en el hogar, sin depender de referidos informales ni de un intermediario ajeno al servicio, ChambApp es una aplicación móvil de intermediación bajo demanda que conecta directamente a clientes con prestadores verificados, mostrando disponibilidad real y una tarifa de referencia transparente antes de confirmar la contratación.
