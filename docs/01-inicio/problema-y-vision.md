# Descripción del problema y visión del sistema

## Situación actual

En Costa Rica, la contratación de servicios de limpieza de tanque séptico, transporte de carga (flete) y reparaciones de urgencia en el hogar (fontanería, electricidad menor, carpintería, albañilería y jardinería de urgencia) opera casi exclusivamente mediante redes de referidos informales: boca en boca o grupos de WhatsApp. No existe una plataforma centralizada que conecte a prestadores independientes con clientes; el proceso de contratación depende del azar o de contactos previos.

Existen prestadores formales de gran tamaño en el sector séptico (por ejemplo, Tanques Irazú), pero la gran mayoría de prestadores individuales, en las tres categorías, operan sin visibilidad digital, sin historial verificable y sin ningún mecanismo directo para captar nuevos clientes.

Existe además una figura informal generalista conocida coloquialmente como "marido de alquiler", que ofrece una variedad de reparaciones menores del hogar sin especializarse en la atención inmediata. ChambApp se diferencia de ese modelo al enfocarse específicamente en solicitudes que requieren respuesta con carácter de urgencia.

## Problema a resolver

El problema general se divide en cuatro componentes concretos, cada uno con un caso que lo ilustra y trazable hacia los requerimientos y casos de uso definidos más adelante. Los tres primeros se ven desde el cliente y el cuarto desde el prestador.

**Problema 1 — Descubrimiento y confianza**

Los clientes carecen de una vía confiable para encontrar un prestador disponible ante una necesidad de limpieza séptica, transporte de carga o reparación de urgencia, comparar una tarifa de referencia y validar la calidad del servicio antes de contratar. Cuando no hay un conocido disponible, el cliente termina contratando a una persona de la que no sabe nada, y a quien además debe dejar entrar a su casa.

**Caso concreto (hipotético).** Un domingo por la tarde, una familia en Cartago nota que el tanque séptico de su casa está a punto de rebalsar. Llaman a tres números que tienen guardados de vaciados anteriores: dos no contestan, y el tercero cobra el doble de lo que recuerdan haber pagado la última vez, alegando que "es domingo". Ante la urgencia, buscan en un grupo de WhatsApp del barrio y aparece un número desconocido que ofrece hacerlo más barato. La familia no tiene forma de saber si ese precio es razonable, quién es esa persona ni si alguien la ha contratado antes, y aun así tiene que dejarla entrar a su propiedad antes de que la situación empeore.

**Problema 2 — Confiabilidad operativa y transparencia de tarifa**

Los clientes experimentan ausencias o cancelaciones de última hora, tarifas arbitrarias impuestas sin referencia de mercado, y nula trazabilidad o comprobante del servicio prestado.

**Caso concreto (hipotético).** Un cliente en Turrialba coordina con un fletero, por WhatsApp, que pase a las 8:00 a. m. a recoger unos muebles. A esa hora el fletero no ha llegado ni ha avisado, y el cliente no sabe si debe seguir esperando o buscar otra opción. El fletero llega a las 11:00 a. m., sin explicación, y cobra ₡5 000 más de lo acordado, argumentando el tiempo que "tuvo que esperar en el tráfico".

**Problema 3 — Dependencia de un intermediario sin comunicación directa**

Los clientes que alquilan vivienda carecen de un medio de comunicación directa con el prestador del servicio, dependiendo por completo de que el arrendador gestione la contratación, lo que genera demoras y contradicciones entre lo que indica el arrendador y lo que indica el prestador.

**Caso concreto (real, experiencia de un integrante del equipo).** Una familia que alquilaba un apartamento en la zona de Cartago dependía completamente de su arrendador para conseguir cualquier servicio de fontanería o de arreglos de infraestructura. La coordinación pasaba siempre por él, y las versiones no coincidían: el arrendador aseguraba a la familia que ya había contactado al prestador y que era este quien tenía problemas para llegar en cierto día u hora, mientras que el prestador decía que el arrendador nunca le indicaba días específicos y lo contactaba de forma repentina. Sin comunicación directa con el prestador, la familia no tenía forma de saber cuál versión era cierta ni cuándo iba a recibir el servicio.

**Problema 4 — Sostenibilidad de la intermediación**

Los prestadores informales solo consiguen trabajo por medio de contactos previos y recomendaciones, lo que les deja días sin ingresos aunque haya clientes que necesitan su servicio en la misma zona. No existe un intermediario que conecte a ambas partes porque ese papel tiene un costo, el de dar a conocer a los prestadores, recibir las solicitudes y dar seguimiento a cada servicio, y en el esquema actual nadie recibe nada por hacerlo. Para que la intermediación exista y se mantenga, debe obtener una parte de cada servicio que logra concretar.

**Caso concreto (hipotético).** Un fletero de Paraíso tiene un camión con cajón y trabaja por su cuenta. Su trabajo depende de que alguien lo recomiende o de que vea a tiempo un mensaje en algún grupo de WhatsApp, por lo que hay semanas en que tiene tres o cuatro fletes y otras en que no tiene ninguno. Ha pensado en pagar publicidad en redes sociales, pero tendría que hacerlo por adelantado y sin saber si le va a traer clientes. Lo que le serviría es que alguien le hiciera llegar solicitudes de clientes cercanos y le cobrara solo una parte de los fletes que efectivamente realice.

## Solución propuesta

Se desarrollará una aplicación web adaptable a móviles de intermediación bajo el modelo de oferta y demanda, enfocada en tres categorías de servicio: limpieza de tanque séptico, flete de capacidad media, y reparación de urgencia (fontanería, electricidad menor, carpintería, albañilería y jardinería de urgencia).

El sistema conecta directamente a clientes con prestadores disponibles en su zona, sin necesidad de un intermediario ajeno al servicio (atiende el Problema 3). Los clientes y los prestadores se registran con una cuenta, y cada prestador entrega su identificación, una fotografía de su documento de identidad y una fotografía de perfil, que el Administrador de la Plataforma verifica antes de que pueda recibir solicitudes. Al contratar, el cliente ve el nombre, la fotografía y la calificación del prestador, lo que le permite reconocer a quien llega a su casa (atiende el Problema 1).

El Administrador de la Plataforma mantiene las categorías de servicio, cada una con una tarifa mínima y una tarifa máxima. Ese rango es la tarifa de referencia que el cliente ve antes de publicar su solicitud, y cada prestador propone su tarifa dentro de él, con el traslado incluido. El sistema da seguimiento al estado de cada servicio y genera un comprobante al completarlo (atiende el Problema 2).

Al publicar una solicitud, el cliente elige si paga con tarjeta o en efectivo. Con tarjeta, el sistema solicita al procesador de pagos una reserva por la tarifa máxima de la categoría, y al completarse el servicio cobra la tarifa final. La plataforma cobra una comisión por cada servicio completado, con un porcentaje que el Administrador de la Plataforma define por categoría. La comisión se le descuenta al prestador, de modo que el cliente paga un solo monto y el prestador solo paga cuando gana (atiende el Problema 4). Cada semana, el sistema liquida al prestador lo que cobró con tarjeta, menos las comisiones y menos el saldo pendiente por los servicios que cobró en efectivo, y transfiere el resultado a su cuenta bancaria. Un prestador cuyo saldo pendiente supere los ₡30 000 solo recibe solicitudes con pago con tarjeta hasta que su saldo baje de ese límite.

Queda fuera del alcance: la ejecución física del servicio, la provisión logística de equipos y herramientas, y la resolución de disputas legales entre las partes.

## Visión del sistema

Para propietarios e inquilinos de vivienda, y pequeñas empresas en Costa Rica, que necesitan contratar con rapidez servicios de limpieza de tanque séptico, transporte de carga liviana o mediana, y reparaciones de urgencia en el hogar, sin depender de referidos informales ni de un intermediario ajeno al servicio, ChambApp es una aplicación web adaptable a móviles de intermediación bajo demanda que conecta directamente a clientes con prestadores verificados, mostrando disponibilidad real y una tarifa de referencia transparente antes de confirmar la contratación. A los prestadores informales les ofrece un canal constante de solicitudes en su zona, por el que pagan una comisión solo sobre los servicios que completan.
