ALTER TABLE employees
    ADD COLUMN IF NOT EXISTS user_id BIGINT;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_employee_user'
    ) THEN
        ALTER TABLE employees
            ADD CONSTRAINT fk_employee_user
            FOREIGN KEY (user_id) REFERENCES app_users(user_id);
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS ux_employees_user_id
    ON employees (user_id);