ALTER TABLE service_requests DROP CONSTRAINT ck_service_requests_status;

ALTER TABLE service_requests
    ADD CONSTRAINT ck_service_requests_status CHECK (status IN ('PENDING', 'CANCELLED', 'HIRED'));
