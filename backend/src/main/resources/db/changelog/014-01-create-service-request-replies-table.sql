CREATE TABLE service_request_replies (
    id            UUID           NOT NULL DEFAULT gen_random_uuid(),
    request_id    UUID           NOT NULL,
    provider_id   UUID           NOT NULL,
    proposed_fee  NUMERIC(12, 2) NOT NULL,
    status        VARCHAR(20)    NOT NULL,
    created_at    TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_service_request_replies PRIMARY KEY (id),
    CONSTRAINT uq_service_request_replies_request_id_provider_id UNIQUE (request_id, provider_id),
    CONSTRAINT fk_service_request_replies_request_id FOREIGN KEY (request_id) REFERENCES service_requests (id),
    CONSTRAINT fk_service_request_replies_provider_id FOREIGN KEY (provider_id) REFERENCES user_accounts (id),
    CONSTRAINT ck_service_request_replies_status CHECK (status IN ('PENDING', 'ACCEPTED', 'DISCARDED')),
    CONSTRAINT ck_service_request_replies_proposed_fee CHECK (proposed_fee > 0)
);

CREATE INDEX idx_service_request_replies_provider_id ON service_request_replies (provider_id);
