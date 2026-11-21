CREATE SEQUENCE service_request_number_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE service_requests (
    id                     UUID           NOT NULL DEFAULT gen_random_uuid(),
    request_number         VARCHAR(20)    NOT NULL,
    client_id              UUID           NOT NULL,
    category_id            UUID           NOT NULL,
    canton_id              UUID           NOT NULL,
    address_detail         VARCHAR(200)   NOT NULL,
    description            VARCHAR(500)   NOT NULL,
    payment_method         VARCHAR(20)    NOT NULL,
    status                 VARCHAR(20)    NOT NULL,
    min_fee                NUMERIC(12, 2) NOT NULL,
    max_fee                NUMERIC(12, 2) NOT NULL,
    commission_percentage  NUMERIC(5, 2)  NOT NULL,
    created_at             TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at             TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_service_requests PRIMARY KEY (id),
    CONSTRAINT uq_service_requests_request_number UNIQUE (request_number),
    CONSTRAINT fk_service_requests_client_id FOREIGN KEY (client_id) REFERENCES user_accounts (id),
    CONSTRAINT fk_service_requests_category_id FOREIGN KEY (category_id) REFERENCES service_categories (id),
    CONSTRAINT fk_service_requests_canton_id FOREIGN KEY (canton_id) REFERENCES cantons (id),
    CONSTRAINT ck_service_requests_payment_method CHECK (payment_method IN ('CASH')),
    CONSTRAINT ck_service_requests_status CHECK (status IN ('PENDING', 'CANCELLED')),
    CONSTRAINT ck_service_requests_fee_range CHECK (max_fee >= min_fee AND min_fee > 0),
    CONSTRAINT ck_service_requests_commission CHECK (commission_percentage BETWEEN 0 AND 100)
);

CREATE INDEX idx_service_requests_client_id ON service_requests (client_id);
CREATE INDEX idx_service_requests_status ON service_requests (status);
