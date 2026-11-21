CREATE TABLE user_accounts (
    id               UUID           NOT NULL DEFAULT gen_random_uuid(),
    email            VARCHAR(255)   NOT NULL,
    password_hash    VARCHAR(255)   NOT NULL,
    role             VARCHAR(20)    NOT NULL,
    failed_attempts  INT            NOT NULL DEFAULT 0,
    locked_until     TIMESTAMPTZ    NULL,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_user_accounts PRIMARY KEY (id),
    CONSTRAINT uq_user_accounts_email UNIQUE (email),
    CONSTRAINT ck_user_accounts_role CHECK (role IN ('CLIENT', 'SERVICE_PROVIDER', 'ADMIN')),
    CONSTRAINT ck_user_accounts_attempts CHECK (failed_attempts >= 0)
);
