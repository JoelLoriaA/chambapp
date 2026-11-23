ALTER TABLE provider_profiles
    ADD COLUMN decided_at TIMESTAMPTZ NULL,
    ADD COLUMN decided_by UUID        NULL;

ALTER TABLE provider_profiles
    ADD CONSTRAINT fk_provider_profiles_decided_by
        FOREIGN KEY (decided_by) REFERENCES user_accounts (id);
