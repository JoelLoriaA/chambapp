INSERT INTO user_accounts (email, password_hash, role)
VALUES ('jorge.brenes@correo.cr', '$2a$10$Eq7E6BVSx4RAIW1Tz5VMvO9xtyAmrLPzSIkD2x88rR6j8S1k3FBq2', 'SERVICE_PROVIDER');

INSERT INTO service_requests (request_number, client_id, category_id, canton_id, address_detail, description,
                              payment_method, status, min_fee, max_fee, commission_percentage)
SELECT 'SOL-' || LPAD(nextval('service_request_number_seq')::text, 4, '0'),
       (SELECT id FROM user_accounts WHERE email = 'andrea.chaves@correo.cr'),
       c.id,
       (SELECT k.id FROM cantons k JOIN provinces p ON p.id = k.province_id
         WHERE p.name = 'Cartago' AND k.name = 'Paraíso'),
       'Frente a la iglesia de Paraíso',
       'Se averió el tubo principal del baño',
       'CASH', 'PENDING', c.min_fee, c.max_fee, c.commission_percentage
FROM service_categories c
WHERE c.name = 'Reparación de urgencia';

INSERT INTO service_request_replies (request_id, provider_id, proposed_fee, status)
VALUES ((SELECT id FROM service_requests
          WHERE client_id = (SELECT id FROM user_accounts WHERE email = 'andrea.chaves@correo.cr')
            AND address_detail = 'Frente a la iglesia de Paraíso'),
        (SELECT id FROM user_accounts WHERE email = 'jorge.brenes@correo.cr'),
        30000, 'PENDING');
