
INSERT INTO roles (role_name)
SELECT v.role_name
FROM (VALUES ('ROLE_ADMIN'), ('ROLE_HR'), ('ROLE_EMPLOYEE')) AS v(role_name)
WHERE NOT EXISTS (
    SELECT 1 FROM roles r WHERE r.role_name = v.role_name
);