INSERT INTO service_requests (request_number, client_id, category_id, canton_id, address_detail, description,
                              payment_method, status, min_fee, max_fee, commission_percentage)
SELECT 'SOL-' || LPAD(nextval('service_request_number_seq')::text, 4, '0'),
       (SELECT id FROM user_accounts WHERE email = 'andrea.chaves@correo.cr'),
       c.id,
       (SELECT k.id FROM cantons k JOIN provinces p ON p.id = k.province_id
         WHERE p.name = 'Cartago' AND k.name = 'Turrialba'),
       'Barrio San Cayetano, Turrialba',
       'Fuga de agua en la tubería del baño',
       'CASH', 'PENDING', c.min_fee, c.max_fee, c.commission_percentage
FROM service_categories c
WHERE c.name = 'Reparación de urgencia';
