INSERT INTO provider_profiles (account_id, identification_number, bank_account_iban, status)
SELECT a.id, '100000001', 'CR01510000000012340912', 'ACTIVE'
FROM user_accounts a
WHERE a.email = 'jorge.brenes@correo.cr';

INSERT INTO provider_categories (profile_id, category_id)
SELECT (SELECT p.id FROM provider_profiles p
         WHERE p.account_id = (SELECT a.id FROM user_accounts a WHERE a.email = 'jorge.brenes@correo.cr')),
       (SELECT c.id FROM service_categories c WHERE c.name = 'Reparación de urgencia')
WHERE EXISTS (SELECT 1 FROM provider_profiles p
               WHERE p.account_id = (SELECT a.id FROM user_accounts a WHERE a.email = 'jorge.brenes@correo.cr'))
  AND EXISTS (SELECT 1 FROM service_categories c WHERE c.name = 'Reparación de urgencia');

INSERT INTO provider_coverage_cantons (profile_id, canton_id)
SELECT (SELECT p.id FROM provider_profiles p
         WHERE p.account_id = (SELECT a.id FROM user_accounts a WHERE a.email = 'jorge.brenes@correo.cr')),
       k.id
FROM cantons k
WHERE k.province_id = (SELECT pr.id FROM provinces pr WHERE pr.name = 'Cartago')
  AND k.name IN ('Paraíso', 'Oreamuno', 'Turrialba')
  AND EXISTS (SELECT 1 FROM provider_profiles p
               WHERE p.account_id = (SELECT a.id FROM user_accounts a WHERE a.email = 'jorge.brenes@correo.cr'));
