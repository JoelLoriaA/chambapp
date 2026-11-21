ALTER TABLE services DROP CONSTRAINT ck_services_status;

ALTER TABLE services
    ADD CONSTRAINT ck_services_status
        CHECK (status IN ('CONFIRMED', 'ON_THE_WAY', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'));
