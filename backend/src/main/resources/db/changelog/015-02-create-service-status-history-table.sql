CREATE TABLE service_status_history (
    id           UUID         NOT NULL DEFAULT gen_random_uuid(),
    service_id   UUID         NOT NULL,
    from_status  VARCHAR(20)  NOT NULL,
    to_status    VARCHAR(20)  NOT NULL,
    changed_by   UUID         NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_service_status_history PRIMARY KEY (id),
    CONSTRAINT uq_service_status_history_service_id_to_status UNIQUE (service_id, to_status),
    CONSTRAINT fk_service_status_history_service_id FOREIGN KEY (service_id) REFERENCES services (id),
    CONSTRAINT fk_service_status_history_changed_by FOREIGN KEY (changed_by) REFERENCES user_accounts (id),
    CONSTRAINT ck_service_status_history_from_status
        CHECK (from_status IN ('CONFIRMED', 'ON_THE_WAY', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT ck_service_status_history_to_status
        CHECK (to_status IN ('CONFIRMED', 'ON_THE_WAY', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT ck_service_status_history_transition CHECK (from_status <> to_status)
);

CREATE INDEX idx_service_status_history_changed_by ON service_status_history (changed_by);
