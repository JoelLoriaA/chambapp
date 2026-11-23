CREATE TABLE service_request_dismissals (
    id           UUID         NOT NULL DEFAULT gen_random_uuid(),
    request_id   UUID         NOT NULL,
    provider_id  UUID         NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_service_request_dismissals PRIMARY KEY (id),
    CONSTRAINT uq_service_request_dismissals_request_id_provider_id UNIQUE (request_id, provider_id),
    CONSTRAINT fk_service_request_dismissals_request_id FOREIGN KEY (request_id) REFERENCES service_requests (id),
    CONSTRAINT fk_service_request_dismissals_provider_id FOREIGN KEY (provider_id) REFERENCES user_accounts (id)
);

CREATE INDEX idx_service_request_dismissals_provider_id ON service_request_dismissals (provider_id);
