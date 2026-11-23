CREATE TABLE provider_profiles (
    id                     UUID          NOT NULL DEFAULT gen_random_uuid(),
    account_id             UUID          NOT NULL,
    identification_number  VARCHAR(9)    NOT NULL,
    bank_account_iban      VARCHAR(22)   NOT NULL,
    status                 VARCHAR(30)   NOT NULL DEFAULT 'PENDING_VERIFICATION',
    rejection_reason       VARCHAR(500)  NULL,
    created_at             TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at             TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_provider_profiles PRIMARY KEY (id),
    CONSTRAINT uq_provider_profiles_account_id UNIQUE (account_id),
    CONSTRAINT uq_provider_profiles_identification_number UNIQUE (identification_number),
    CONSTRAINT fk_provider_profiles_account_id FOREIGN KEY (account_id) REFERENCES user_accounts (id),
    CONSTRAINT ck_provider_profiles_identification_number CHECK (identification_number ~ '^[0-9]{9}$'),
    CONSTRAINT ck_provider_profiles_bank_account_iban CHECK (bank_account_iban ~ '^CR[0-9]{20}$'),
    CONSTRAINT ck_provider_profiles_status CHECK (status IN ('PENDING_VERIFICATION', 'ACTIVE', 'REJECTED'))
);

CREATE INDEX idx_provider_profiles_status ON provider_profiles (status);

CREATE TABLE provider_categories (
    id           UUID         NOT NULL DEFAULT gen_random_uuid(),
    profile_id   UUID         NOT NULL,
    category_id  UUID         NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_provider_categories PRIMARY KEY (id),
    CONSTRAINT uq_provider_categories_profile_id_category_id UNIQUE (profile_id, category_id),
    CONSTRAINT fk_provider_categories_profile_id FOREIGN KEY (profile_id) REFERENCES provider_profiles (id),
    CONSTRAINT fk_provider_categories_category_id FOREIGN KEY (category_id) REFERENCES service_categories (id)
);

CREATE INDEX idx_provider_categories_category_id ON provider_categories (category_id);

CREATE TABLE provider_coverage_cantons (
    id          UUID         NOT NULL DEFAULT gen_random_uuid(),
    profile_id  UUID         NOT NULL,
    canton_id   UUID         NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_provider_coverage_cantons PRIMARY KEY (id),
    CONSTRAINT uq_provider_coverage_cantons_profile_id_canton_id UNIQUE (profile_id, canton_id),
    CONSTRAINT fk_provider_coverage_cantons_profile_id FOREIGN KEY (profile_id) REFERENCES provider_profiles (id),
    CONSTRAINT fk_provider_coverage_cantons_canton_id FOREIGN KEY (canton_id) REFERENCES cantons (id)
);

CREATE INDEX idx_provider_coverage_cantons_canton_id ON provider_coverage_cantons (canton_id);
