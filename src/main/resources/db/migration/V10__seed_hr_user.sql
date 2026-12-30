INSERT INTO app_users (email, password_hash, enabled, created_at)
VALUES ('hr@example.com', '$2a$10$Uq.klQZWH8p7qbyyHh6ZHeB6s/M92.X0H48ICJlXW.q68/MGBl9am', true, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.user_id, r.role_id
FROM app_users u
JOIN roles r ON r.role_name = 'ROLE_HR'
WHERE u.email = 'hr@example.com'
ON CONFLICT DO NOTHING;

