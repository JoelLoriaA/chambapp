--liquibase formatted sql

--changeset paolo1698:018-02
ALTER TABLE user_accounts ADD COLUMN full_name VARCHAR(150);
ALTER TABLE user_accounts ADD COLUMN phone VARCHAR(20);

WITH existing_accounts AS (
    SELECT id, email, ROW_NUMBER() OVER (ORDER BY email) AS account_number
    FROM user_accounts
)
UPDATE user_accounts AS account
SET full_name = CASE account.email
        WHEN 'admin@chambapp.cr' THEN 'Administrador de la Plataforma'
        WHEN 'andrea.chaves@correo.cr' THEN 'Andrea Chaves Rojas'
        WHEN 'jorge.brenes@correo.cr' THEN 'Jorge Brenes'
        ELSE 'Cuenta existente'
    END,
    phone = CASE account.email
        WHEN 'admin@chambapp.cr' THEN '80000000'
        WHEN 'andrea.chaves@correo.cr' THEN '80000002'
        WHEN 'jorge.brenes@correo.cr' THEN '80000003'
        ELSE LPAD((60000000 + existing_accounts.account_number)::TEXT, 8, '0')
    END
FROM existing_accounts
WHERE account.id = existing_accounts.id;

ALTER TABLE user_accounts ALTER COLUMN full_name SET NOT NULL;
ALTER TABLE user_accounts ALTER COLUMN phone SET NOT NULL;

ALTER TABLE user_accounts ADD CONSTRAINT uq_user_accounts_phone UNIQUE (phone);
--rollback ALTER TABLE user_accounts DROP CONSTRAINT uq_user_accounts_phone;
--rollback ALTER TABLE user_accounts DROP COLUMN phone;
--rollback ALTER TABLE user_accounts DROP COLUMN full_name;
