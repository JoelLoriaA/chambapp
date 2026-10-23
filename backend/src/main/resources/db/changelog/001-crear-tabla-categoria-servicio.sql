CREATE TABLE categoria_servicio (
    id                  UUID           NOT NULL DEFAULT gen_random_uuid(),
    nombre              VARCHAR(80)    NOT NULL,
    tarifa_minima       NUMERIC(12, 2) NOT NULL,
    tarifa_maxima       NUMERIC(12, 2) NOT NULL,
    porcentaje_comision NUMERIC(5, 2)  NOT NULL,
    activa              BOOLEAN        NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_categoria_servicio PRIMARY KEY (id),
    CONSTRAINT uq_categoria_servicio_nombre UNIQUE (nombre),
    CONSTRAINT ck_categoria_servicio_tarifa_minima CHECK (tarifa_minima > 0),
    CONSTRAINT ck_categoria_servicio_rango_tarifa CHECK (tarifa_maxima >= tarifa_minima),
    CONSTRAINT ck_categoria_servicio_porcentaje_comision CHECK (porcentaje_comision BETWEEN 0 AND 100)
);
