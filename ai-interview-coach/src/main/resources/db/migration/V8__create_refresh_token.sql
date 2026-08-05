CREATE TABLE auth_refresh_token (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash CHAR(64) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    revoked_at TIMESTAMP,
    replaced_by_token_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_auth_refresh_token_user
        FOREIGN KEY (user_id)
            REFERENCES app_user(id)
            ON DELETE CASCADE,
    CONSTRAINT fk_auth_refresh_token_replacement
        FOREIGN KEY (replaced_by_token_id)
            REFERENCES auth_refresh_token(id)
            ON DELETE SET NULL,
    CONSTRAINT uk_auth_refresh_token_hash UNIQUE (token_hash)
);

CREATE INDEX idx_auth_refresh_token_user_active
    ON auth_refresh_token(user_id, revoked_at, expires_at);
