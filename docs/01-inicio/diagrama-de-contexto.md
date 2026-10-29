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