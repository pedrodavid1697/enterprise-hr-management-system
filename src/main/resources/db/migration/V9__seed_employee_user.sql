INSERT INTO app_users (email, password_hash, enabled, created_at)
VALUES ('david@company.com', '$2a$10$Pu.YLTrKLUA5J4I7tsHXKuAjCkFIqsUppddx9WSrbETHnjaJNMkzu', true, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.user_id, r.role_id
FROM app_users u
JOIN roles r ON r.role_name = 'ROLE_EMPLOYEE'
WHERE u.email = 'david@company.com'
ON CONFLICT DO NOTHING;