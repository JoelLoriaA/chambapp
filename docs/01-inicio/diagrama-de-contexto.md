## 5.2 Diagrama de contexto

El siguiente diagrama modela el ecosistema de información en torno a **ChambApp**, visualizado como una caja negra.

*Nota sobre las entidades:* `Cliente`, `Prestador de Servicio`, `Administrador de la Plataforma` y `Tiempo` corresponden a los actores documentados del sistema. El `Procesador de Pagos` figura como la entidad externa responsable de las operaciones financieras, según los requerimientos de la plataforma (CU-15, CU-16, CU-17).

```mermaid
flowchart LR
    %% Definición de estilos para que los subgrafos sean invisibles
    classDef invisible fill:none,stroke:none;
    
    %% Subgrafo Izquierdo (Actores que interactúan mayormente de ida)
    subgraph Izquierda [ ]
        direction TB
        Cliente((Cliente))
        Tiempo((Tiempo))
    end

    %% Sistema Central
    Sistema[ChambApp]

    %% Subgrafo Derecho (Actores que interactúan mayormente de vuelta)
    subgraph Derecha [ ]
        direction TB
        Prestador((Prestador<br>de Servicio))
        Admin((Administrador<br>de la Plataforma))
        Procesador((Procesador<br>de Pagos))
    end

    %% --- CONEXIONES ---
    
    %% Cliente <-> Sistema
    Cliente -- "Credenciales,<br>Solicitud,<br>Calificación" --> Sistema
    Sistema -- "Tarifa,<br>Notificación,<br>Comprobante" --> Cliente

    %% Tiempo -> Sistema
    Tiempo -- "Cierre semanal<br>(lun 4AM)" --> Sistema

    %% Prestador <-> Sistema
    Prestador -- "Credenciales, Perfil,<br>Disponibilidad,<br>Tarifa, Estado" --> Sistema
    Sistema -- "Veredicto,<br>Solicitudes,<br>Liquidación" --> Prestador

    %% Admin <-> Sistema
    Admin -- "Credenciales,<br>Veredictos,<br>Categorías, Filtros" --> Sistema
    Sistema -- "Pendientes,<br>Catálogo,<br>Comisiones" --> Admin

    %% Procesador <-> Sistema
    Sistema -- "Reserva, Cobro,<br>Liberación,<br>Transferencia" --> Procesador
    Procesador -- "Referencia tarjeta,<br>Aprobación,<br>Confirmación, Resultado" --> Sistema

    %% Flujos Directos (Cruzados)
    Cliente -- "Datos de tarjeta<br>(Directo)" --> Procesador
    Cliente -. "Pago en efectivo" .-> Prestador

    %% Aplicar estilo invisible a los subgrafos
    class Izquierda,Derecha invisible;
```
## 5.2.1 Matriz de flujos de datos del diagrama de contexto

La siguiente tabla detalla cada uno de los flujos de información representados en el diagrama de contexto de **ChambApp**, indicando la entidad de origen, la entidad de destino, el dato o conjunto de datos intercambiado y el caso de uso asociado que lo justifica. Los flujos se agrupan según la entidad externa o actor involucrado, e incluyen tanto las interacciones directas con el sistema como los flujos cruzados entre actores (p. ej., el pago en efectivo entre Cliente y Prestador, o el envío directo de datos de tarjeta al Procesador de Pagos).


| Origen | Destino | Flujo (Dato) | Caso de Uso asociado |
|---|---|---|---|
| Cliente | ChambApp | Credenciales | CU-08, CU-09 |
| Cliente | ChambApp | Solicitud | CU-01 |
| Cliente | ChambApp | Calificación | CU-06 |
| ChambApp | Cliente | Tarifa | CU-01 |
| ChambApp | Cliente | Notificación | CU-05 |
| ChambApp | Cliente | Comprobante | CU-12 |
| Tiempo | ChambApp | Cierre semanal (lun 4AM) | CU-17 |
| Prestador de Servicio | ChambApp | Credenciales | CU-02 |
| Prestador de Servicio | ChambApp | Perfil | CU-02 |
| Prestador de Servicio | ChambApp | Disponibilidad | CU-14 |
| Prestador de Servicio | ChambApp | Tarifa | CU-03 |
| Prestador de Servicio | ChambApp | Estado | CU-05 |
| ChambApp | Prestador de Servicio | Veredicto | CU-10 |
| ChambApp | Prestador de Servicio | Solicitudes | CU-03 |
| ChambApp | Prestador de Servicio | Liquidación | CU-17 |
| Administrador de la Plataforma | ChambApp | Credenciales | CU-09 |
| Administrador de la Plataforma | ChambApp | Veredictos | CU-10 |
| Administrador de la Plataforma | ChambApp | Categorías | CU-11 |
| Administrador de la Plataforma | ChambApp | Filtros | CU-07 |
| ChambApp | Administrador de la Plataforma | Pendientes | CU-10 |
| ChambApp | Administrador de la Plataforma | Catálogo | CU-11 |
| ChambApp | Administrador de la Plataforma | Comisiones | CU-07 |
| ChambApp | Procesador de Pagos | Reserva | CU-16 |
| ChambApp | Procesador de Pagos | Cobro | CU-16 |
| ChambApp | Procesador de Pagos | Liberación | CU-15, CU-16 |
| ChambApp | Procesador de Pagos | Transferencia | CU-17 |
| Procesador de Pagos | ChambApp | Referencia tarjeta | CU-16 |
| Procesador de Pagos | ChambApp | Aprobación | CU-16 |
| Procesador de Pagos | ChambApp | Confirmación | CU-15, CU-16 |
| Procesador de Pagos | ChambApp | Resultado | CU-17 |
| Cliente | Procesador de Pagos | Datos de tarjeta (Directo) | CU-16 |
| Cliente | Prestador de Servicio | Pago en efectivo | CU-16 (Alternativo) |

