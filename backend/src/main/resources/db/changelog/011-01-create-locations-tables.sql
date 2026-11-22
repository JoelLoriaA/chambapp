CREATE TABLE provinces (
    id          UUID         NOT NULL DEFAULT gen_random_uuid(),
    name        VARCHAR(50)  NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_provinces PRIMARY KEY (id),
    CONSTRAINT uq_provinces_name UNIQUE (name)
);

CREATE TABLE cantons (
    id           UUID         NOT NULL DEFAULT gen_random_uuid(),
    province_id  UUID         NOT NULL,
    name         VARCHAR(80)  NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_cantons PRIMARY KEY (id),
    CONSTRAINT fk_cantons_province_id FOREIGN KEY (province_id) REFERENCES provinces (id),
    CONSTRAINT uq_cantons_province_id_name UNIQUE (province_id, name)
);

CREATE INDEX idx_cantons_province_id ON cantons (province_id);
