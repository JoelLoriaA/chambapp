[//]: # (Versión 1.0.0)
[//]: # (Plantilla para requerimientos suplementarios)
[//]: # (Autor: Leonardo Camacho)
[//]: # (Fecha: 2024-10-19)
[//]: # (Licencia: CC BY-NC-SA 4.0)
[//]: # (Etiquetas: requerimientos, plantilla)

# Requerimiento Suplementario: RS-03 — Identificación y autenticación de clientes y prestadores

## Estatus

Propuesto

## Contexto

ChambApp pone en contacto a personas que no se conocen, y en dos de sus tres categorías el Prestador de Servicio entra a la vivienda del Cliente. El Problema 1 nace de que hoy el cliente no tiene cómo saber quién es el prestador, y el prestador atiende a quien lo llame. Si la plataforma no garantiza quién está detrás de cada cuenta, traslada ese mismo riesgo a la aplicación: cualquiera podría publicar, responder o presentarse a un servicio a nombre de otro.

## Requerimiento

El sistema deberá garantizar que toda acción quede atribuida a una persona identificada y que cada persona acceda únicamente a las funciones de su rol:

1. Toda función distinta del registro de cuenta y del inicio de sesión exige una sesión iniciada.
2. Cada función está disponible solo para el rol que le corresponde: Cliente, Prestador de Servicio o Administrador de la Plataforma.
3. La contraseña tiene al menos 8 caracteres e incluye al menos una letra y un número.
4. Después de 5 intentos fallidos consecutivos de inicio de sesión, la cuenta queda bloqueada durante 15 minutos.
5. El sistema no muestra ni entrega la contraseña de una cuenta en texto legible a ninguna persona, incluido el Administrador de la Plataforma.
6. Antes de contratar y hasta que el servicio termine, el Cliente ve el nombre completo y la fotografía de perfil del Prestador de Servicio, que son los mismos que el Administrador de la Plataforma verificó.
7. El número completo de la tarjeta del Cliente lo recibe y lo conserva únicamente el procesador de pagos. El sistema solo almacena la marca de la tarjeta y sus últimos cuatro dígitos, y no muestra ni entrega el número completo a ninguna persona, incluido el Administrador de la Plataforma.

## Justificación

Categoría FURPS+: Funcionalidad — seguridad. La promesa de prestadores verificados de la visión solo se sostiene si la identidad comprobada en el registro es la misma que usa la cuenta después. El punto 6 responde a la pregunta que se hace el cliente cuando alguien toca a su puerta: si esa persona es la que contrató. El punto 7 protege al Cliente que paga con tarjeta: si alguien obtuviera acceso a los datos del sistema, no encontraría números de tarjeta con los cuales cobrar.

## Implicaciones

Requiere control de acceso por rol en todas las funciones del sistema, lo que condiciona los lineamientos del backend del PC2. Requiere almacenar las fotografías del documento de identidad y de perfil, y restringir la del documento al Administrador de la Plataforma. Requiere que todo cobro con tarjeta se haga por medio del procesador de pagos, que es un sistema externo, usando una referencia de la tarjeta en lugar de su número.

## Alternativas Consideradas

Iniciar sesión con un código enviado al teléfono en lugar de contraseña. Se descarta para este alcance porque depende de un servicio externo de mensajería.

Permitir el uso de la aplicación sin cuenta para consultar prestadores. Se descarta porque expone los perfiles a personas no identificadas.

## Decisión

Se acepta el requerimiento con inicio de sesión por correo electrónico y contraseña, verificación de identidad del prestador a cargo del Administrador de la Plataforma, y acceso por rol.

## Requerimientos funcionales implicados

- RF-02: Registrar perfil de prestador (CU-02, CU-14)
- RF-05: Contratar prestador (CU-04)
- RF-09: Registrar cuenta de cliente (CU-08)
- RF-10: Iniciar sesión (CU-09)
- RF-11: Verificar prestador (CU-10)
- RF-16: Pagar servicio (CU-16)

## Referencias

[Descripción del problema](../../01-inicio/problema-y-vision.md), Problema 1 y visión del sistema; ISO/IEC 25010:2023 (SQuaRE).

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-10-11
