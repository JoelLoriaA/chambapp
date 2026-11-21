CREATE TABLE services (
    id           UUID           NOT NULL DEFAULT gen_random_uuid(),
    request_id   UUID           NOT NULL,
    client_id    UUID           NOT NULL,
    provider_id  UUID           NOT NULL,
    final_fee    NUMERIC(12, 2) NOT NULL,
    status       VARCHAR(20)    NOT NULL,
    created_at   TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_services PRIMARY KEY (id),
    CONSTRAINT uq_services_request_id UNIQUE (request_id),
    CONSTRAINT fk_services_request_id FOREIGN KEY (request_id) REFERENCES service_requests (id),
    CONSTRAINT fk_services_client_id FOREIGN KEY (client_id) REFERENCES user_accounts (id),
    CONSTRAINT fk_services_provider_id FOREIGN KEY (provider_id) REFERENCES user_accounts (id),
    CONSTRAINT ck_services_status CHECK (status IN ('CONFIRMED')),
    CONSTRAINT ck_services_final_fee CHECK (final_fee > 0)
);

CREATE INDEX idx_services_client_id ON services (client_id);
CREATE INDEX idx_services_provider_id ON services (provider_id);
