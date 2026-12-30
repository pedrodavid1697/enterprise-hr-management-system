CREATE TABLE IF NOT EXISTS login_audit (
    audit_id BIGSERIAL,
    user_id BIGINT,
    email VARCHAR(255) NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT login_audit_pkey PRIMARY KEY (audit_id),
    CONSTRAINT fk_audit_user
        FOREIGN KEY (user_id)
        REFERENCES app_users(user_id)
        ON DELETE SET NULL
);

